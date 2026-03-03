package com.alura.literatura.principal;

import com.alura.literatura.exception.ApiConexaoException;
import com.alura.literatura.exception.JsonConversaoException;
import com.alura.literatura.exception.LivroDuplicadoException;
import com.alura.literatura.exception.LivroNaoEncontradoException;
import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LivroRepository;
import com.alura.literatura.service.ConsumoApi;
import com.alura.literatura.service.ConverteDados;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private static final String BASE_URL = "https://gutendex.com/books/";

    private final Scanner scanner = new Scanner(System.in);
    private final ConsumoApi consumoApi = new ConsumoApi();
    private final ConverteDados converteDados = new ConverteDados();
    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;

    public Principal(LivroRepository livroRepository, AutorRepository autorRepository) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
    }

    public void exibirMenu() {
        int opcao = -1;
        while (opcao != 0) {
            String menu = """

                    ╔═════════════════════════════════════════════╗
                    ║       LITERALURA - CATÁLOGO DE LIVROS       ║
                    ╠═════════════════════════════════════════════╣
                    ║  1 - Buscar livro pelo título               ║
                    ║  2 - Listar livros registrados              ║
                    ║  3 - Listar autores registrados             ║
                    ║  4 - Listar autores vivos em um ano         ║
                    ║  5 - Listar livros em um determinado idioma ║
                    ║  6 - Top 10 livros mais baixados            ║
                    ║  7 - Buscar autor pelo nome                 ║
                    ║  0 - Sair                                   ║
                    ╚═════════════════════════════════════════════╝
                    Escolha uma opção:""";
            System.out.println(menu);

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("\n⚠ Opção inválida! Digite um número.");
                continue;
            }

            switch (opcao) {
                case 1 -> buscarLivroPeloTitulo();
                case 2 -> listarLivrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosNoAno();
                case 5 -> listarLivrosPorIdioma();
                case 6 -> listarTop10Livros();
                case 7 -> buscarAutorPeloNome();
                case 0 -> System.out.println("\n✅ Aplicação encerrada. Até logo!");
                default -> System.out.println("\n⚠ Opção inválida!");
            }
        }
    }

    private void buscarLivroPeloTitulo() {
        System.out.println("\nDigite o título do livro que deseja buscar:");
        String titulo = scanner.nextLine().trim();

        if (titulo.isEmpty()) {
            System.out.println("\n⚠ O título não pode estar vazio.");
            return;
        }

        String endereco = BASE_URL + "?search=" + URLEncoder.encode(titulo, StandardCharsets.UTF_8);

        try {
            String json = consumoApi.obterDados(endereco);
            DadosResposta resposta = converteDados.obterDados(json, DadosResposta.class);

            if (resposta.livros() == null || resposta.livros().isEmpty()) {
                throw new LivroNaoEncontradoException("Nenhum livro encontrado para: \"" + titulo + "\"");
            }

            DadosLivro dadosLivro = resposta.livros().get(0);

            if (livroRepository.existsByGutendexId(dadosLivro.gutendexId())) {
                throw new LivroDuplicadoException(
                        "O livro \"" + dadosLivro.titulo() + "\" já está registrado no banco de dados.");
            }

            Livro livro = new Livro(dadosLivro);

            if (dadosLivro.autores() != null && !dadosLivro.autores().isEmpty()) {
                DadosAutor dadosAutor = dadosLivro.autores().get(0);
                Optional<Autor> autorExistente = autorRepository.findByNomeIgnoreCase(dadosAutor.nome());

                Autor autor;
                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor(dadosAutor);
                    autor = autorRepository.save(autor);
                }

                livro.setAutor(autor);
            }

            livroRepository.save(livro);
            System.out.println("\n✅ Livro registrado com sucesso!");
            System.out.println(livro);

        } catch (ApiConexaoException e) {
            System.out.println("\n❌ Erro de conexão com a API: " + e.getMessage());
        } catch (JsonConversaoException e) {
            System.out.println("\n❌ Erro ao processar dados da API: " + e.getMessage());
        } catch (LivroNaoEncontradoException e) {
            System.out.println("\n❌ " + e.getMessage());
        } catch (LivroDuplicadoException e) {
            System.out.println("\n⚠ " + e.getMessage());
        }
    }

    private void listarLivrosRegistrados() {
        List<Livro> livros = livroRepository.findAll();

        if (livros.isEmpty()) {
            System.out.println("\n📭 Nenhum livro registrado ainda.");
            return;
        }

        System.out.println("\n📚 Livros registrados:");
        livros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("\n📭 Nenhum autor registrado ainda.");
            return;
        }

        System.out.println("\n✍ Autores registrados:");
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosNoAno() {
        System.out.println("\nDigite o ano para verificar autores vivos:");

        int ano;
        try {
            ano = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("\n⚠ Ano inválido! Digite um número inteiro.");
            return;
        }

        List<Autor> autores = autorRepository.findAutoresVivosNoAno(ano);

        if (autores.isEmpty()) {
            System.out.println("\n📭 Nenhum autor encontrado vivo no ano " + ano + ".");
            return;
        }

        System.out.println("\n✍ Autores vivos no ano " + ano + ":");
        autores.forEach(System.out::println);
    }

    private void listarLivrosPorIdioma() {
        System.out.println("""

                Digite o código do idioma:
                  es - Espanhol
                  en - Inglês
                  fr - Francês
                  pt - Português
                """);

        String idioma = scanner.nextLine().trim().toLowerCase();

        if (idioma.isEmpty()) {
            System.out.println("\n⚠ O idioma não pode estar vazio.");
            return;
        }

        List<Livro> livros = livroRepository.findByIdiomaContainingIgnoreCase(idioma);

        if (livros.isEmpty()) {
            System.out.println("\n📭 Nenhum livro encontrado no idioma: " + idioma);
            return;
        }

        System.out.println("\n📚 Livros no idioma '" + idioma + "':");
        livros.forEach(System.out::println);
    }

    private void listarTop10Livros() {
        List<Livro> livros = livroRepository.findTop10ByOrderByNumeroDeDownloadsDesc();

        if (livros.isEmpty()) {
            System.out.println("\n📭 Nenhum livro registrado ainda.");
            return;
        }

        System.out.println("\n🏆 Top 10 livros mais baixados:");
        for (int i = 0; i < livros.size(); i++) {
            Livro livro = livros.get(i);
            System.out.printf("  %d. %s - %d downloads%n",
                    i + 1, livro.getTitulo(), livro.getNumeroDeDownloads());
        }
    }

    private void buscarAutorPeloNome() {
        System.out.println("\nDigite o nome do autor:");
        String nome = scanner.nextLine().trim();

        if (nome.isEmpty()) {
            System.out.println("\n⚠ O nome não pode estar vazio.");
            return;
        }

        List<Autor> autores = autorRepository.findByNomeContainingIgnoreCase(nome);

        if (autores.isEmpty()) {
            System.out.println("\n❌ Nenhum autor encontrado com o nome: \"" + nome + "\"");
            return;
        }

        System.out.println("\n✍ Autores encontrados:");
        autores.forEach(System.out::println);
    }
}

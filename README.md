# 📚 LiterAlura — Catálogo de Livros

Um catálogo de livros interativo via console, desenvolvido em Java com Spring Boot. A aplicação consome a API pública do [Gutendex](https://gutendex.com/) (Project Gutenberg) para buscar livros, salva os dados em um banco PostgreSQL e oferece diversas opções de consulta.

Este projeto foi criado como desafio do programa **Oracle Next Education (ONE)** em parceria com a **Alura**.

---

## ✨ Funcionalidades

O menu interativo oferece **7 opções**:

| # | Opção | Descrição |
|---|-------|-----------|
| 1 | Buscar livro pelo título | Pesquisa na API do Gutendex e salva no banco |
| 2 | Listar livros registrados | Mostra todos os livros salvos localmente |
| 3 | Listar autores registrados | Mostra todos os autores com seus livros |
| 4 | Listar autores vivos em um ano | Filtra autores que estavam vivos em determinado ano |
| 5 | Listar livros por idioma | Filtra livros pelo código de idioma (en, pt, es, fr…) |
| 6 | Top 10 mais baixados | Ranking dos livros com mais downloads |
| 7 | Buscar autor pelo nome | Pesquisa autores pelo nome no banco |

---

## 🛠 Tecnologias utilizadas

- **Java 17**
- **Spring Boot 4.0.3**
- **Spring Data JPA** — persistência e consultas ao banco de dados
- **PostgreSQL** — banco de dados relacional
- **Jackson Databind** — desserialização de JSON da API
- **Maven** — gerenciamento de dependências e build
- **java.net.http.HttpClient** — consumo da API REST (sem dependências externas)

---

## 📁 Estrutura do projeto

```
src/main/java/com/alura/literatura/
│
├── LiteraturaApplication.java          # Ponto de entrada (CommandLineRunner)
│
├── model/
│   ├── Autor.java                      # Entidade JPA — Autor
│   ├── Livro.java                      # Entidade JPA — Livro
│   ├── DadosAutor.java                 # Record DTO — mapeamento do JSON (Person)
│   ├── DadosLivro.java                 # Record DTO — mapeamento do JSON (Book)
│   └── DadosResposta.java              # Record DTO — resposta da API
│
├── repository/
│   ├── AutorRepository.java            # Repositório JPA com consulta JPQL
│   └── LivroRepository.java            # Repositório JPA com derived queries
│
├── service/
│   ├── ConsumoApi.java                 # Cliente HTTP para a API Gutendex
│   └── ConverteDados.java              # Conversor JSON → objetos Java
│
├── exception/
│   ├── ApiConexaoException.java        # Erro de conexão com a API
│   ├── JsonConversaoException.java     # Erro ao converter JSON
│   ├── LivroNaoEncontradoException.java # Livro não encontrado na busca
│   └── LivroDuplicadoException.java    # Livro já existe no banco
│
└── principal/
    └── Principal.java                  # Menu interativo do console
```

---

## 🚀 Como rodar

### Pré-requisitos

- Java 17 ou superior instalado
- PostgreSQL rodando localmente (ou acessível via rede)

### 1. Crie o banco de dados

```sql
CREATE DATABASE literatura;
```

### 2. Configure as variáveis de ambiente

Você pode definir as variáveis abaixo ou usar os valores padrão (`localhost`, `literatura`, `postgres`, `postgres`):

| Variável | Descrição | Padrão |
|----------|-----------|--------|
| `DB_HOST` | Host do PostgreSQL | `localhost` |
| `DB_NAME` | Nome do banco | `literatura` |
| `DB_USER` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | `postgres` |

### 3. Execute a aplicação

```bash
./mvnw spring-boot:run
```

No Windows:

```cmd
.\mvnw.cmd spring-boot:run
```

O menu interativo aparecerá no terminal — é só escolher uma opção e seguir as instruções!

---

## 🌐 API utilizada

**Gutendex** — https://gutendex.com/

Uma API JSON gratuita para dados de livros do Project Gutenberg. A aplicação utiliza o endpoint de busca `/books?search=` para encontrar livros pelo título.

---

## 📝 Licença

Projeto desenvolvido para fins educacionais.

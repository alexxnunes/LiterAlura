package com.alura.literatura.repository;

import com.alura.literatura.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByGutendexId(Integer gutendexId);

    List<Livro> findByIdiomaContainingIgnoreCase(String idioma);

    List<Livro> findTop10ByOrderByNumeroDeDownloadsDesc();
}

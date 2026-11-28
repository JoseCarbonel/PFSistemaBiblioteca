package com.example.biblioteca_backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.biblioteca_backend.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Busca libros cuyo titulo contenga el texto, sin importar mayusculas
    List<Libro> findByTituloContainingIgnoreCase(String titulo);
}
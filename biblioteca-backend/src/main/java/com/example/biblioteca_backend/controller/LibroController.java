package com.example.biblioteca_backend.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.example.biblioteca_backend.model.Libro;
import com.example.biblioteca_backend.model.Usuario;
import com.example.biblioteca_backend.repository.LibroRepository;
import com.example.biblioteca_backend.repository.UsuarioRepository;

@RestController
@RequestMapping("/api")
public class LibroController {

    private final LibroRepository libroRepo;
    private final UsuarioRepository usuarioRepo;

    public LibroController(LibroRepository libroRepo, UsuarioRepository usuarioRepo) {
        this.libroRepo = libroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    // GET /api/libros   o   GET /api/libros?titulo=cien
    @GetMapping("/libros")
    public List<Libro> listar(@RequestParam(required = false) String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return libroRepo.findAll();
        }
        return libroRepo.findByTituloContainingIgnoreCase(titulo);
    }

    @GetMapping("/libros/{id}")
    public Libro buscar(@PathVariable Long id) {
        return libroRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El libro no existe"));
    }

    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAll();
    }
}
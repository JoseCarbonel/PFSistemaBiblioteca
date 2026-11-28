package com.example.biblioteca_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.example.biblioteca_backend.model.Libro;
import com.example.biblioteca_backend.model.Usuario;
import com.example.biblioteca_backend.repository.LibroRepository;
import com.example.biblioteca_backend.repository.UsuarioRepository;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final LibroRepository libroRepo;
    private final UsuarioRepository usuarioRepo;

    public DatosIniciales(LibroRepository libroRepo, UsuarioRepository usuarioRepo) {
        this.libroRepo = libroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public void run(String... args) {
        if (libroRepo.count() == 0) {
            libroRepo.save(crearLibro("Cien años de soledad", "Gabriel García Márquez", "978-0307474728", 3));
            libroRepo.save(crearLibro("Don Quijote de la Mancha", "Miguel de Cervantes", "978-8420412146", 2));
            libroRepo.save(crearLibro("La ciudad y los perros", "Mario Vargas Llosa", "978-8420471839", 1));
            libroRepo.save(crearLibro("Los ríos profundos", "José María Arguedas", "978-8437604947", 0));
        }
        if (usuarioRepo.count() == 0) {
            usuarioRepo.save(crearUsuario("Ana Torres", "ana@correo.com"));
            usuarioRepo.save(crearUsuario("Luis Ramos", "luis@correo.com"));
            usuarioRepo.save(crearUsuario("María Quispe", "maria@correo.com"));
        }
    }

    private Libro crearLibro(String titulo, String autor, String isbn, int stock) {
        Libro l = new Libro();
        l.setTitulo(titulo);
        l.setAutor(autor);
        l.setIsbn(isbn);
        l.setStock(stock);
        return l;
    }

    private Usuario crearUsuario(String nombre, String email) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        return u;
    }
}
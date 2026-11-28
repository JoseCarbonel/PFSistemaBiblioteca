package com.example.biblioteca_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.biblioteca_backend.model.Libro;
import com.example.biblioteca_backend.model.Reserva;
import com.example.biblioteca_backend.model.Usuario;
import com.example.biblioteca_backend.repository.LibroRepository;
import com.example.biblioteca_backend.repository.ReservaRepository;
import com.example.biblioteca_backend.repository.UsuarioRepository;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepo;
    private final LibroRepository libroRepo;
    private final UsuarioRepository usuarioRepo;

    public ReservaService(ReservaRepository reservaRepo, LibroRepository libroRepo,
                          UsuarioRepository usuarioRepo) {
        this.reservaRepo = reservaRepo;
        this.libroRepo = libroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    // ===== PROCESO 3: Reserva con cola de espera =====
    @Transactional
    public Reserva crear(Long usuarioId, Long libroId) {

        Usuario usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe"));
        Libro libro = libroRepo.findById(libroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El libro no existe"));

        // Regla 1: solo se reserva si no hay ejemplares
        if (libro.getStock() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El libro tiene stock, solicite un préstamo");
        }

        // Regla 2: no se puede reservar dos veces el mismo libro
        if (reservaRepo.existsByUsuarioIdAndLibroIdAndEstadoIn(usuarioId, libroId, List.of("EN_COLA", "DISPONIBLE"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya tiene una reserva de este libro");
        }

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setLibro(libro);
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setEstado("EN_COLA");
        return reservaRepo.save(reserva);
    }

    public List<Reserva> listarPorUsuario(Long usuarioId) {
        return reservaRepo.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Reserva cancelar(Long reservaId) {
        Reserva reserva = reservaRepo.findById(reservaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La reserva no existe"));

        if (!reserva.getEstado().equals("EN_COLA") && !reserva.getEstado().equals("DISPONIBLE")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La reserva ya está " + reserva.getEstado());
        }

        boolean teniaEjemplarGuardado = reserva.getEstado().equals("DISPONIBLE");
        reserva.setEstado("CANCELADA");
        reservaRepo.save(reserva);

        // Si tenia un ejemplar guardado, ese ejemplar pasa al siguiente de la cola
        if (teniaEjemplarGuardado) {
            liberarEjemplar(reserva.getLibro());
        }
        return reserva;
    }

    // Se llama cuando un ejemplar queda libre (devolucion o reserva cancelada):
    // - si hay alguien en la cola, su reserva pasa a DISPONIBLE (el ejemplar queda guardado)
    // - si no hay cola, el ejemplar vuelve al stock
    @Transactional
    public void liberarEjemplar(Libro libro) {
        Optional<Reserva> siguiente =
                reservaRepo.findFirstByLibroIdAndEstadoOrderByFechaReservaAsc(libro.getId(), "EN_COLA");

        if (siguiente.isPresent()) {
            Reserva reserva = siguiente.get();
            reserva.setEstado("DISPONIBLE");
            reservaRepo.save(reserva);
        } else {
            libro.setStock(libro.getStock() + 1);
            libroRepo.save(libro);
        }
    }
}
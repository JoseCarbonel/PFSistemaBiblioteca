package com.example.biblioteca_backend.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.biblioteca_backend.model.Libro;
import com.example.biblioteca_backend.model.Prestamo;
import com.example.biblioteca_backend.model.Reserva;
import com.example.biblioteca_backend.model.Usuario;
import com.example.biblioteca_backend.repository.LibroRepository;
import com.example.biblioteca_backend.repository.PrestamoRepository;
import com.example.biblioteca_backend.repository.ReservaRepository;
import com.example.biblioteca_backend.repository.UsuarioRepository;

@Service
public class PrestamoService {

    private static final int MAX_PRESTAMOS_ACTIVOS = 3;
    private static final int MAX_DIAS = 15;
    private static final double MULTA_POR_DIA = 1.0; // S/ 1.00 por cada dia de retraso

    private final PrestamoRepository prestamoRepo;
    private final LibroRepository libroRepo;
    private final UsuarioRepository usuarioRepo;
    private final ReservaRepository reservaRepo;
    private final ReservaService reservaService;

    public PrestamoService(PrestamoRepository prestamoRepo, LibroRepository libroRepo,
                           UsuarioRepository usuarioRepo, ReservaRepository reservaRepo,
                           ReservaService reservaService) {
        this.prestamoRepo = prestamoRepo;
        this.libroRepo = libroRepo;
        this.usuarioRepo = usuarioRepo;
        this.reservaRepo = reservaRepo;
        this.reservaService = reservaService;
    }

    // ===== PROCESO 1: Préstamo con reglas =====
    @Transactional
    public Prestamo crear(Long usuarioId, Long libroId, int dias) {

        Usuario usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe"));
        Libro libro = libroRepo.findById(libroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El libro no existe"));

        // Regla 1: dias permitidos
        if (dias < 1 || dias > MAX_DIAS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los días deben estar entre 1 y " + MAX_DIAS);
        }

        // Regla 2: maximo de prestamos activos
        if (prestamoRepo.countByUsuarioIdAndEstado(usuarioId, "ACTIVO") >= MAX_PRESTAMOS_ACTIVOS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya tiene " + MAX_PRESTAMOS_ACTIVOS + " préstamos activos");
        }

        // Regla 3: no puede tener prestamos vencidos sin devolver
        if (prestamoRepo.existsByUsuarioIdAndEstadoAndFechaVencimientoBefore(usuarioId, "ACTIVO", LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario tiene préstamos vencidos, debe devolverlos primero");
        }

        // Regla 4: debe haber un ejemplar disponible.
        // Si el usuario tenia una reserva DISPONIBLE, el ejemplar ya estaba guardado
        // para el, asi que no se descuenta el stock otra vez.
        Optional<Reserva> reservaLista =
                reservaRepo.findFirstByUsuarioIdAndLibroIdAndEstado(usuarioId, libroId, "DISPONIBLE");

        if (reservaLista.isPresent()) {
            Reserva reserva = reservaLista.get();
            reserva.setEstado("CUMPLIDA");
            reservaRepo.save(reserva);
        } else {
            if (libro.getStock() <= 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay stock, puede reservar el libro");
            }
            libro.setStock(libro.getStock() - 1);
            libroRepo.save(libro);
        }

        // Si pasa todas las reglas, se registra el prestamo
        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaVencimiento(LocalDate.now().plusDays(dias));
        prestamo.setMulta(0);
        prestamo.setEstado("ACTIVO");
        return prestamoRepo.save(prestamo);
    }

    public List<Prestamo> listarPorUsuario(Long usuarioId) {
        return prestamoRepo.findByUsuarioId(usuarioId);
    }

    // ===== PROCESO 2: Devolución con multa =====
    @Transactional
    public Prestamo devolver(Long prestamoId) {

        Prestamo prestamo = prestamoRepo.findById(prestamoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El préstamo no existe"));

        if (!prestamo.getEstado().equals("ACTIVO")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El préstamo ya fue devuelto");
        }

        // Calculo de la multa: dias entre la fecha de vencimiento y hoy
        LocalDate hoy = LocalDate.now();
        long diasRetraso = ChronoUnit.DAYS.between(prestamo.getFechaVencimiento(), hoy);
        double multa = 0;
        if (diasRetraso > 0) {
            multa = diasRetraso * MULTA_POR_DIA;
        }

        prestamo.setFechaDevolucion(hoy);
        prestamo.setMulta(multa);
        prestamo.setEstado("DEVUELTO");
        prestamoRepo.save(prestamo);

        // El ejemplar queda libre: pasa a la cola de reservas o vuelve al stock
        reservaService.liberarEjemplar(prestamo.getLibro());

        return prestamo;
    }
}
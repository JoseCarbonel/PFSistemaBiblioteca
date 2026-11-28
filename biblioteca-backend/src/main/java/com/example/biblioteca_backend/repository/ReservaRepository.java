package com.example.biblioteca_backend.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.biblioteca_backend.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioId(Long usuarioId);

    // La reserva mas antigua en cola de un libro
    Optional<Reserva> findFirstByLibroIdAndEstadoOrderByFechaReservaAsc(Long libroId, String estado);

    // La reserva lista para recoger de un usuario y un libro
    Optional<Reserva> findFirstByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, String estado);

    // Evita reservas duplicadas
    boolean existsByUsuarioIdAndLibroIdAndEstadoIn(Long usuarioId, Long libroId, List<String> estados);
}
package com.example.biblioteca_backend.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.biblioteca_backend.model.Prestamo;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByUsuarioId(Long usuarioId);

    // Cuantos prestamos ACTIVOS tiene un usuario
    long countByUsuarioIdAndEstado(Long usuarioId, String estado);

    // Tiene algun prestamo ACTIVO cuya fecha de vencimiento ya paso?
    boolean existsByUsuarioIdAndEstadoAndFechaVencimientoBefore(Long usuarioId, String estado, LocalDate fecha);
}
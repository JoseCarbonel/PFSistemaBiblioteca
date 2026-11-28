package com.example.biblioteca_backend.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.biblioteca_backend.model.Prestamo;
import com.example.biblioteca_backend.service.PrestamoService;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    // Datos que enviara el formulario de Angular
    public record PrestamoRequest(Long usuarioId, Long libroId, int dias) {}

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    // Proceso 1
    @PostMapping
    public Prestamo solicitar(@RequestBody PrestamoRequest req) {
        return prestamoService.crear(req.usuarioId(), req.libroId(), req.dias());
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Prestamo> listarPorUsuario(@PathVariable Long usuarioId) {
        return prestamoService.listarPorUsuario(usuarioId);
    }

    // Proceso 2
    @PutMapping("/{id}/devolver")
    public Prestamo devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }
}
package com.example.biblioteca_backend.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import com.example.biblioteca_backend.model.Reserva;
import com.example.biblioteca_backend.service.ReservaService;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    public record ReservaRequest(Long usuarioId, Long libroId) {}

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Proceso 3
    @PostMapping
    public Reserva reservar(@RequestBody ReservaRequest req) {
        return reservaService.crear(req.usuarioId(), req.libroId());
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Reserva> listarPorUsuario(@PathVariable Long usuarioId) {
        return reservaService.listarPorUsuario(usuarioId);
    }

    @PutMapping("/{id}/cancelar")
    public Reserva cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id);
    }
}
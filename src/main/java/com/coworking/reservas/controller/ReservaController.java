package com.coworking.reservas.controller;

import jakarta.validation.Valid;
import com.coworking.reservas.dto.ReservaRequest;
import com.coworking.reservas.dto.ReservaResponse;
import com.coworking.reservas.domain.Reserva;
import com.coworking.reservas.service.ReservaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest request) {
        Reserva reserva = reservaService.criar(
                request.getSalaId(),
                request.getData(),
                request.getHoraInicio(),
                request.getHoraFim(),
                request.getResponsavel()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new ReservaResponse(reserva));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar (@PathVariable Long id) {
        reservaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/agenda")
    public ResponseEntity<List<ReservaResponse>> consultarAgenda(@RequestParam LocalDate data) {
        List<ReservaResponse> agenda = reservaService.consultarAgendaDoDia(data)
                .stream()
                .map(ReservaResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(agenda);
    }
}
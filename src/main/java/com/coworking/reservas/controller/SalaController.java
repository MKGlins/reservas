package com.coworking.reservas.controller;

import com.coworking.reservas.dto.SalaRequest;
import com.coworking.reservas.dto.SalaResponse;
import com.coworking.reservas.domain.Sala;
import com.coworking.reservas.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    @PostMapping
    public ResponseEntity<SalaResponse> create(@Valid @RequestBody SalaRequest request) {
        Sala salaCriada = salaService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new SalaResponse(salaCriada));
    }

    @GetMapping
    public ResponseEntity<List<SalaResponse>> listarTodas() {
        List<SalaResponse> salas = salaService.buscarTodos().stream()
                .map(SalaResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(salas);
    }

    @GetMapping("/livres")
    public ResponseEntity<List<SalaResponse>> listarLivres(
            @RequestParam LocalDate data,
            @RequestParam LocalTime horaInicio,
            @RequestParam LocalTime horaFim) {
        List<SalaResponse> salas = salaService.listarLivres(data, horaInicio, horaFim).stream()
                .map(SalaResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(salas);
    }
}
package com.coworking.reservas.dto;

import com.coworking.reservas.domain.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaResponse {
    private final Long id;
    private final String nomeSala;
    private final LocalDate data;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;
    private final String responsavel;
    private final String status;

    public ReservaResponse(Reserva reserva) {
        this.id = reserva.getId();
        this.nomeSala = reserva.getSala().getNome();
        this.data = reserva.getData();
        this.horaInicio = reserva.getHoraInicio();
        this.horaFim = reserva.getHoraFim();
        this.responsavel = reserva.getResponsavel();
        this.status = reserva.getStatus().name();
    }

    public Long getId() { return id; }
    public String getNomeSala() { return nomeSala; }
    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public String getResponsavel() { return responsavel; }
    public String getStatus() { return status; }
}
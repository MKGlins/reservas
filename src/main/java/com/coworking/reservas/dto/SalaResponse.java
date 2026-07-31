package com.coworking.reservas.dto;

import com.coworking.reservas.domain.Sala;
import com.coworking.reservas.domain.TipoSala;

public class SalaResponse {

    private final Long id;
    private final String nome;
    private final  TipoSala tipo;
    private final  Integer capacidade;

    public SalaResponse(Sala sala) {
        this.id = sala.getId();
        this.nome = sala.getNome();
        this.tipo = sala.getTipo();
        this.capacidade = sala.getCapacidade();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoSala getTipo() { return tipo; }
    public Integer getCapacidade() { return capacidade; }

}
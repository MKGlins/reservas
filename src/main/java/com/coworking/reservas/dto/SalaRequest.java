package com.coworking.reservas.dto;

import com.coworking.reservas.domain.TipoSala;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SalaRequest {

    @NotBlank(message = "O nome da sala é obrigatório")
    private String nome;

    @NotNull(message = "O tipo da sala é obrigatório")
    private TipoSala tipo;

    @NotNull(message = "A capacidade é obrigatória")
    @Positive(message = "A capacidade deve ser maior que zero")
    private Integer capacidade;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public TipoSala getTipo() { return tipo; }
    public void setTipo(TipoSala tipo) { this.tipo = tipo; }

    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }

}
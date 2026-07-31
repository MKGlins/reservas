package com.coworking.reservas.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import com.coworking.reservas.domain.Sala;
import com.coworking.reservas.dto.SalaRequest;
import com.coworking.reservas.exception.ErroDeNegocioException;
import com.coworking.reservas.exception.RecursoNaoEncontradoException;
import com.coworking.reservas.repository.ReservaRepository;
import com.coworking.reservas.repository.SalaRepository;
import org.springframework.stereotype.Service;

@Service
public class SalaService {

    private final SalaRepository salaRepository;
    private final ReservaRepository reservaRepository;

    public SalaService(SalaRepository salaRepository, ReservaRepository reservaRepository) {
        this.salaRepository = salaRepository;
        this.reservaRepository = reservaRepository;
    }

    public Sala cadastrar(SalaRequest request) {
        salaRepository.findByNomeIgnoreCase(request.getNome()).ifPresent(salaExistente -> {
            throw new ErroDeNegocioException("Já existe uma sala com o nome '" + request.getNome() + "'");
        });
        Sala sala = new Sala(request.getNome(), request.getTipo(), request.getCapacidade());
        return salaRepository.save(sala);
    }

    public List<Sala> buscarTodos(){
        return salaRepository.findAll();
    }

    public Sala buscarPorId(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada com id " + id));
    }

    public List<Sala> listarLivres(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        if (!horaFim.isAfter(horaInicio)) {
            throw new ErroDeNegocioException("A hora de fim deve ser posterior a hora de inicio");
        }
        return salaRepository.findAll().stream()
                .filter(sala -> reservaRepository.buscarConflitos(sala.getId(), data, horaInicio, horaFim).isEmpty())
                .collect(Collectors.toList());
    }
}
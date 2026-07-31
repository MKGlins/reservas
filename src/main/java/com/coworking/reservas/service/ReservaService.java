package com.coworking.reservas.service;

import com.coworking.reservas.domain.Reserva;
import com.coworking.reservas.domain.Sala;
import com.coworking.reservas.domain.StatusReserva;
import com.coworking.reservas.exception.ConflitoHorarioException;
import com.coworking.reservas.exception.ErroDeNegocioException;
import com.coworking.reservas.exception.RecursoNaoEncontradoException;
import com.coworking.reservas.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaService salaService;

    public ReservaService(ReservaRepository reservaRepository, SalaService salaService) {
        this.reservaRepository = reservaRepository;
        this.salaService = salaService;
    }

    public Reserva criar(Long salaId, LocalDate data, LocalTime horaInicio, LocalTime horaFim, String responsavel) {
        if (!horaFim.isAfter(horaInicio)) {
            throw new ErroDeNegocioException("A hora de fim deve ser posterior a hora de inicio");
        }

        Sala sala = salaService.buscarPorId(salaId);

        List<Reserva> conflitos = reservaRepository.buscarConflitos(salaId, data, horaInicio, horaFim);
        if (!conflitos.isEmpty()) {
            throw new ConflitoHorarioException(
                    "Ja existe uma reserva para a sala '" + sala.getNome() + "' no horário informado");
        }

        Reserva reserva = new Reserva(sala, data, horaInicio, horaFim, responsavel);
        return reservaRepository.save(reserva);
    }

    public void cancelar(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva nao encontrada com id " + id));
        reserva.setStatus(StatusReserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    public List<Reserva> consultarAgendaDoDia(LocalDate data) {
        return reservaRepository.findByDataAndStatusOrderByHoraInicioAsc(data, StatusReserva.CONFIRMADA);
    }


}
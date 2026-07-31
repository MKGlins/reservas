package com.coworking.reservas.repository;

import com.coworking.reservas.domain.StatusReserva;
import com.coworking.reservas.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("SELECT r FROM Reserva r "
            + "WHERE r.sala.id = :salaId "
            + "AND r.data = :data "
            + "AND r.status = com.coworking.reservas.domain.StatusReserva.CONFIRMADA "
            + "AND r.horaInicio < :horaFim "
            + "AND r.horaFim > :horaInicio")
    List<Reserva> buscarConflitos(@Param("salaId") Long salaId,
                                  @Param("data") LocalDate data,
                                  @Param("horaInicio") LocalTime horaInicio,
                                  @Param("horaFim") LocalTime horaFim);

    List<Reserva> findByDataAndStatusOrderByHoraInicioAsc(LocalDate data, StatusReserva status);

}
package com.coworking.reservas.repository;

import java.util.Optional;
import com.coworking.reservas.domain.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    Optional<Sala> findByNomeIgnoreCase(String nome);

}

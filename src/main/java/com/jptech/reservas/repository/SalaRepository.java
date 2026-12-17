package com.jptech.reservas.repository;

import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaRepository extends JpaRepository<Sala, Long> {
    List<Sala> findAllByOrderByIdAsc();

}

package com.jptech.reservas.repository;

import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.StatusReserva;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    @Query("""
            SELECT COUNT(r) > 0
            FROM Reserva r
            WHERE r.sala.id = :salaId
            AND r.status <> :status
            AND r.inicio < :fim
            AND r.fim > :inicio
            """)
    boolean existeConflito(@Param("salaId") Long salaId,
                           @Param("status") StatusReserva status,
                           @Param("fim") LocalDateTime fim,
                           @Param("inicio") LocalDateTime inicio
    );

    List<Reserva> findAllByOrderByIdAsc();

    boolean existsBySalaId(Long id);

    boolean existsByUsuarioId(Long id);
}

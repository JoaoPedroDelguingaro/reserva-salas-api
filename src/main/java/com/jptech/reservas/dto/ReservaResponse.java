package com.jptech.reservas.dto;

import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.StatusReserva;

import java.time.LocalDateTime;

public record ReservaResponse(Long id,
                              Long usuario,
                              String nome,
                              Long sala,
                              LocalDateTime inicio,
                              LocalDateTime fim,
                              StatusReserva status) {

    public ReservaResponse(Reserva r) {
        this(
                r.getId(),
                r.getUsuario().getId(),
                r.getUsuario().getNome(),
                r.getSala().getId(),
                r.getInicio(),
                r.getFim(),
                r.getStatus()
        );
    }
}

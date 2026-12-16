package com.jptech.reservas.dto;

import com.jptech.reservas.model.Sala;

public record SalaResponse(Long id, Integer capacidade,
                           boolean ativa) {

    public SalaResponse(Sala sala){
        this(
                sala.getId(),
                sala.getCapacidade(),
                sala.isAtiva()
        );
    }
}

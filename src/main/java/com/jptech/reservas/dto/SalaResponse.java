package com.jptech.reservas.dtos;

import com.jptech.reservas.model.Sala;

public record SalaDto(Long id, Integer capacidade, boolean ativa) {
    SalaDto(Sala sala){
        this(sala.getId(), sala.getCapacidade(), sala.isAtiva());
    }
}

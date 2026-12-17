package com.jptech.reservas.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SalaRequest(@NotNull(message = "É obrigatório a capacidade ")
                          @Positive(message = "A capacidade deve ser maior que 0")
                          Integer capacidade) {
}

package com.jptech.reservas.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SalaRequest(@NotNull @Positive Integer capacidade) {
}

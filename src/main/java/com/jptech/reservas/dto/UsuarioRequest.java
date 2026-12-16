package com.jptech.reservas.dto;

import jakarta.validation.constraints.NotBlank;

public record UsuarioRequest(@NotBlank String nome) {
}

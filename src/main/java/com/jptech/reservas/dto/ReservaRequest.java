package com.jptech.reservas.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservaRequest(@NotNull(message = "O id do usuario é obrigatório")
                             Long usuarioId,
                             @NotNull (message = "O id da sala é obrigatório")
                             Long salaId,
                             @NotNull(message = "A data e hora de início são obrigatórias")
                             LocalDateTime inicio,
                             @NotNull(message = "A data e hora de fim são obrigatórias")
                             LocalDateTime fim) {
}

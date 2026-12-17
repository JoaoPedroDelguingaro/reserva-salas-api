package com.jptech.reservas.dto;

import com.jptech.reservas.model.Sala;
import com.jptech.reservas.model.Usuario;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservaRequest(@NotNull Long usuarioId,
                             @NotNull Long salaId,
                             @NotNull LocalDateTime inicio,
                             @NotNull LocalDateTime fim) {
}

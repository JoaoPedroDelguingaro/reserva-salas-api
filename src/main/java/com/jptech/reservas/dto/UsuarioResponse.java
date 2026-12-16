package com.jptech.reservas.dto;

import com.jptech.reservas.model.Usuario;

public record UsuarioResponse(Long id, String nome) {

    public UsuarioResponse(Usuario u){
        this(
                u.getId(),
                u.getNome()
        );
    }
}

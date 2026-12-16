package com.jptech.reservas.service;

import com.jptech.reservas.dto.UsuarioRequest;
import com.jptech.reservas.dto.UsuarioResponse;
import com.jptech.reservas.model.Usuario;
import com.jptech.reservas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    public UsuarioResponse criarUsuario(UsuarioRequest dto){
        return new UsuarioResponse(repository.save(new Usuario(dto.nome())));
    }

    public UsuarioResponse buscarUsuario(Long id){
        var usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));
        return new UsuarioResponse(usuario);
    }

    public List<UsuarioResponse> listarUsuarios(){
        return repository.findAll()
                .stream()
                .map(UsuarioResponse::new)
                .toList();
    }
}


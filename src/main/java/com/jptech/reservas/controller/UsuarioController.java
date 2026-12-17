package com.jptech.reservas.controller;

import com.jptech.reservas.dto.UsuarioRequest;
import com.jptech.reservas.dto.UsuarioResponse;
import com.jptech.reservas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid UsuarioRequest dto){
        var response = service.criarUsuario(dto);
        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(){
        var response = service.listarUsuarios();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable Long id){
        var response = service.buscarUsuario(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/atualizar")
    public ResponseEntity<UsuarioResponse> atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioRequest dto){
        var response = service.atualizaUsuario(dto, id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> remover(@PathVariable Long id){
        var response = service.removerUsuario(id);
        return ResponseEntity.ok(response);
    }
}


package com.jptech.reservas.controller;

import com.jptech.reservas.dto.SalaRequest;
import com.jptech.reservas.dto.SalaResponse;
import com.jptech.reservas.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salas")
public class SalaController {

    @Autowired
    private SalaService service;

    @PostMapping
    public ResponseEntity<SalaResponse> criar(@RequestBody @Valid SalaRequest dto){
        var response = service.criarSala(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SalaResponse>> listar(){
        var response = service.listarSalas();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalaResponse> buscar(@PathVariable Long id){
        var response = service.buscarSala(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<String> desativar(@PathVariable Long id){
        var response = service.desativarSala(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<String> reativar(@PathVariable Long id){
        var response = service.reativarSala(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> remover(@PathVariable Long id){
        var response = service.removerSala(id);
        return ResponseEntity.ok(response);
    }
}


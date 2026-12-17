package com.jptech.reservas.controller;

import com.jptech.reservas.dto.ReservaRequest;
import com.jptech.reservas.dto.ReservaResponse;
import com.jptech.reservas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    @Autowired
    private ReservaService service;

    @PostMapping
    public ResponseEntity<ReservaResponse> reservar(@RequestBody @Valid ReservaRequest dto){
        var response = service.reservar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public Page<ReservaResponse> listar(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.listarReservas(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscar(@PathVariable Long id){
        var response = service.buscarReserva(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable Long id){
        var response = service.cancelarReserva(id);
        return ResponseEntity.ok(response);
    }
}


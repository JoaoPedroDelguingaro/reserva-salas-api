package com.jptech.reservas.service;

import com.jptech.reservas.dto.ReservaRequest;
import com.jptech.reservas.dto.ReservaResponse;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.StatusReserva;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.SalaRepository;
import com.jptech.reservas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepo;

    @Autowired
    private SalaRepository salaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    public ReservaResponse reservar(ReservaRequest dto){
        var sala = salaRepo.findById(dto.salaId())
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));

        var usuario = usuarioRepo.findById(dto.usuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));

        var reserva = new Reserva(usuario, sala, dto.inicio(), dto.fim());

        var existe = reservaRepo.existeConflito(sala.getId(), StatusReserva.CANCELADA, dto.fim(), dto.inicio());

        if(existe){
            throw new ValidacaoException("Sala com reserva ativa nesse periodo");
        }

        return new ReservaResponse(reservaRepo.save(reserva));
    }
}


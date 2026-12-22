package com.jptech.reservas.service;

import com.jptech.reservas.dto.ReservaRequest;
import com.jptech.reservas.dto.ReservaResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.StatusReserva;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.SalaRepository;
import com.jptech.reservas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepo;

    @Autowired
    private SalaRepository salaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Transactional  // a checagem de conflito e o save rodam na mesma transação, para a reserva
    // ser criada por inteiro ou não ser criada.
    public ReservaResponse reservar(ReservaRequest dto) {
        var sala = salaRepo.findById(dto.salaId())
                .orElseThrow(() -> new NaoEncontradoException("Sala não encontrada"));

        var usuario = usuarioRepo.findById(dto.usuarioId())
                .orElseThrow(() -> new NaoEncontradoException("Usuario não encontrado"));

        var reserva = new Reserva(usuario, sala, dto.inicio(), dto.fim());

        var existe = reservaRepo.existeConflito(sala.getId(), StatusReserva.CANCELADA, dto.fim(), dto.inicio());

        if (existe) {
            throw new ValidacaoException("Sala com reserva ativa nesse periodo");
        }

        return new ReservaResponse(reservaRepo.save(reserva));
    }

    // Transação somente leitura: o DTO acessa sala e usuário (LAZY),
    // que só carregam com a sessão do Hibernate aberta.
    @Transactional(readOnly = true)
    public ReservaResponse buscarReserva(Long id) {
        var reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Reserva não encontrada"));
        return new ReservaResponse(reserva);
    }

    // Transação somente leitura: o DTO acessa sala e usuário (LAZY),
    // que só carregam com a sessão do Hibernate aberta.
    @Transactional(readOnly = true)
    public Page<ReservaResponse> listarReservas(Pageable pageable) {
        return reservaRepo.findAll(pageable).map(ReservaResponse::new);
    }

    @Transactional // a mudança de status é gravada ao fim da transação,
                  // sem precisar chamar save. Sem a transação, o cancelamento não seria persistido.
    public ReservaResponse cancelarReserva(Long id) {
        var reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new NaoEncontradoException( "Reserva não encontrada"));

        reserva.cancelarReserva();

        return new ReservaResponse(reserva);
    }
}
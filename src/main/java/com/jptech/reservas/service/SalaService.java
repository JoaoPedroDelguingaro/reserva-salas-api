package com.jptech.reservas.service;

import com.jptech.reservas.dto.SalaRequest;
import com.jptech.reservas.dto.SalaResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.SalaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {
    @Autowired
    private SalaRepository repository;

    @Autowired
    private ReservaRepository reservaRepo;

    public SalaResponse criarSala(SalaRequest dto) {
        return new SalaResponse(repository.save(new Sala(dto.capacidade())));
    }

    public SalaResponse buscarSala(Long id) {
        var sala = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Sala não encontrada"));
        return new SalaResponse(sala);
    }

    public List<SalaResponse> listarSalas() {
        return repository.findAllByOrderByIdAsc()
                .stream()
                .map(SalaResponse::new)
                .toList();
    }

    @Transactional // a mudança de status é gravada ao fim da transação ,
                  // sem precisar chamar save. Sem a transação, a desativação não seria persistido.
    public String desativarSala(Long id) {
        var sala = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Sala não encontrada"));
        sala.desativarSala();

        return "Sala " + id + " desativada.";
    }

    @Transactional // a mudança de status é gravada ao fim da transação ,
                  // sem precisar chamar save. Sem a transação, o reativação não seria persistido.
    public String reativarSala(Long id) {
        var sala = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Sala não encontrada"));
        sala.reativarSala();

        return "Sala " + id + " reativada.";
    }

    @Transactional //garante que checagem e o delete rodem juntos
    public String removerSala(Long id){
        var sala = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Sala não encontrada"));

        var temReserva = reservaRepo.existsBySalaId(id);

        if(temReserva){
            throw new ValidacaoException("Sala ja possui reservas");
        }

        repository.delete(sala);
        return "Sala " + id +" foi removida.";
    }
}


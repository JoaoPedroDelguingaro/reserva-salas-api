package com.jptech.reservas.service;

import com.jptech.reservas.dto.SalaRequest;
import com.jptech.reservas.dto.SalaResponse;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.repository.SalaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {
    @Autowired
    private SalaRepository repository;

    public SalaResponse criarSala(SalaRequest dto) {
        return new SalaResponse(repository.save(new Sala(dto.capacidade())));
    }

    public SalaResponse buscarSala(Long id) {
        var sala = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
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
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
        sala.desativarSala();

        return "Sala " + id + " desativada.";
    }

    @Transactional // a mudança de status é gravada ao fim da transação ,
                  // sem precisar chamar save. Sem a transação, o reativação não seria persistido.
    public String reativarSala(Long id) {
        var sala = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sala não encontrada"));
        sala.reativarSala();

        return "Sala " + id + " reativada.";
    }
}


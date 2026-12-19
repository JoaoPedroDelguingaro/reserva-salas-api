package com.jptech.reservas.service;

import com.jptech.reservas.dto.UsuarioRequest;
import com.jptech.reservas.dto.UsuarioResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Usuario;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private ReservaRepository reservaRepo;

    public UsuarioResponse criarUsuario(UsuarioRequest dto) {
        return new UsuarioResponse(repository.save(new Usuario(dto.nome())));
    }

    public UsuarioResponse buscarUsuario(Long id) {
        var usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuario não encontrado"));
        return new UsuarioResponse(usuario);
    }

    public List<UsuarioResponse> listarUsuarios() {
        return repository.findAllByOrderByIdAsc()
                .stream()
                .map(UsuarioResponse::new)
                .toList();
    }

    @Transactional // a mudança do nome é gravada ao fim da transação ,
    // sem precisar chamar save. Sem a transação, o nome alterado não seria persistido.
    public UsuarioResponse atualizaUsuario(UsuarioRequest dto, Long id) {
        var usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuario não encontrado"));

        usuario.atualizar(dto.nome());
        return new UsuarioResponse(usuario);
    }

    @Transactional //garante que checagem e o delete rodem juntos
    public String removerUsuario(Long id){
        var usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuario não encontrado"));

        var temReserva = reservaRepo.existsByUsuarioId(id);

        if(temReserva){
            throw new ValidacaoException("Usuario ja possui reservas");
        }

        repository.delete(usuario);
        return usuario.getNome() + " do id: " + id + " foi removido.";
    }
}


package com.jptech.reservas.service;

import com.jptech.reservas.dto.UsuarioRequest;
import com.jptech.reservas.dto.UsuarioResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Usuario;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {
    @InjectMocks
    private UsuarioService service;

    @Mock
    private UsuarioRepository usuarioRepo;

    @Mock
    private ReservaRepository reservaRepo;

    @Test
    void deveRetornarListaVaziaQuandoNaoHaUsuarios() {
        BDDMockito.given(usuarioRepo.findAllByOrderByIdAsc())
                .willReturn(List.of());

        var lista = service.listarUsuarios();

        Assertions.assertTrue(lista.isEmpty());
        BDDMockito.then(usuarioRepo).should().findAllByOrderByIdAsc();
    }

    @Test
    void deveRetornarListaDeUsuariosQuandoTiverUsuarios() {
        var usuario = new Usuario("Maria");
        BDDMockito.given(usuarioRepo.findAllByOrderByIdAsc())
                .willReturn(List.of(usuario));

        var lista = service.listarUsuarios();

        Assertions.assertEquals(1, lista.size());
        Assertions.assertEquals("Maria", lista.get(0).nome());
        BDDMockito.then(usuarioRepo).should().findAllByOrderByIdAsc();
    }

    @Test
    void deveLancarExceptionQuandoUsuarioNaoFoiEncontrado() {
        BDDMockito.given(usuarioRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () -> service.buscarUsuario(99L));
    }

    @Test
    void deveRetornarUsuarioQuandoFoiEncontrado() {
        var usuario = new Usuario("Maria");
        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        var busca = service.buscarUsuario(1L);

        Assertions.assertEquals(new UsuarioResponse(usuario), busca);
        BDDMockito.then(usuarioRepo).should().findById(1L);
    }

    @Test
    void deveLancarExceptionAoTentarAtualizarUsuarioNaoEncontrado() {
        var dto = new UsuarioRequest("Jaqueline");

        BDDMockito.given(usuarioRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class,
                () -> service.atualizaUsuario(dto, 99L));
    }

    @Test
    void deveAtualizarUsuarioQuandoEncontrado() {
        var dto = new UsuarioRequest("Jaqueline");
        var usuario = Mockito.spy(new Usuario("Maria"));

        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        var atualizado = service.atualizaUsuario(dto, 1L);

        Assertions.assertEquals(new UsuarioResponse(usuario), atualizado);
        BDDMockito.then(usuarioRepo).should().findById(1L);
        BDDMockito.then(usuario).should().atualizar(dto.nome());
    }

    @Test
    void deveLancarExceptionAoTentarRemoverUsuarioNaoEncontrado() {
        BDDMockito.given(usuarioRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () -> service.removerUsuario(99L));
    }

    @Test
    void deveLancarExceptionAoTentarRemoverUsuarioComReserva() {
        var usuario = new Usuario("Maria");
        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        BDDMockito.given(reservaRepo.existsByUsuarioId(1L)).willReturn(true);

        Assertions.assertThrows(ValidacaoException.class, () -> service.removerUsuario(1L));
    }

    @Test
    void deveRemoverUsuarioQuandoEncontradaENaoTiverReserva() {
        var usuario = new Usuario("Maria");
        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        BDDMockito.given(reservaRepo.existsByUsuarioId(1L)).willReturn(false);

        var mensagem = service.removerUsuario(1L);

        Assertions.assertEquals("Maria do id: 1 foi removido.", mensagem);
        BDDMockito.then(usuarioRepo).should().findById(1L);
        BDDMockito.then(reservaRepo).should().existsByUsuarioId(1L);
        BDDMockito.then(usuarioRepo).should().delete(usuario);
    }
}
package com.jptech.reservas.service;

import com.jptech.reservas.dto.SalaResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.SalaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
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
public class SalaServiceTest {

    @InjectMocks
    private SalaService service;

    @Mock
    private SalaRepository salaRepo;

    @Mock
    private ReservaRepository reservaRepo;

    @Test
    @DisplayName("eve retornar uma lista vazia quando ha salas cadastradas")
    void deveRetornarListaVaziaQuandoNaoHaSalas(){
        BDDMockito.given(salaRepo.findAllByOrderByIdAsc())
                .willReturn(List.of());

        var lista = service.listarSalas();

        Assertions.assertTrue(lista.isEmpty());
        BDDMockito.then(salaRepo).should().findAllByOrderByIdAsc();
    }

    @Test
    @DisplayName("deve retornar uma lista de salas quando tiver salas cadastradas")
    void deveRetornarListaDeSalasQuandoTiverSalas(){
        var sala = new Sala(30);
        BDDMockito.given(salaRepo.findAllByOrderByIdAsc())
                .willReturn(List.of(sala));

        var lista = service.listarSalas();

        Assertions.assertEquals(1,lista.size());
        Assertions.assertEquals(30, lista.get(0).capacidade());
        BDDMockito.then(salaRepo).should().findAllByOrderByIdAsc();
    }


    @Test
    @DisplayName("deve lançar exception quando a busca nao encontrar sala com o id passado")
    void deveLancarExceptionQuandoSalaNaoFoiEncontrada(){
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.buscarSala(1L));
    }

    @Test
    @DisplayName("deve retornar sala encontrada pelo id passadi")
    void deveRetornarSalaQuandoFoiEncontrada(){
        var sala = new Sala(30);
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        var busca = service.buscarSala(1L);

        Assertions.assertEquals(new SalaResponse(sala), busca);
        BDDMockito.then(salaRepo).should().findById(1L);
    }

    @Test
    @DisplayName("deve lançar exception ao tentar reativar sala nao encontrada pelo id passado")
    void deveLancarExceptionAoTentarReativarSalaNaoEncontrada(){
        BDDMockito.given(salaRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.reativarSala(99L));
    }

    @Test
    @DisplayName("deve reativar sala encontrada pelo id passado")
    void deveReativarSalaQuandoEncontrada(){
        var sala = Mockito.mock(Sala.class);
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        var mensagem = service.reativarSala(1L);

        Assertions.assertEquals("Sala 1 reativada.", mensagem);
        BDDMockito.then(salaRepo).should().findById(1L);
        BDDMockito.then(sala).should().reativarSala();
    }

    @Test
    @DisplayName("deve lançar exception ao tentar desativar sala nao encontrada pelo id passado")
    void deveLancarExceptionAoTentarDesativarSalaNaoEncontrada(){
        BDDMockito.given(salaRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.desativarSala(99L));
    }

    @Test
    @DisplayName("deve desativar sala encontrada pelo id passado")
    void deveDesativarSalaQuandoEncontrada(){
        var sala = Mockito.mock(Sala.class);
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        var mensagem = service.desativarSala(1L);

        Assertions.assertEquals("Sala 1 desativada.", mensagem);
        BDDMockito.then(salaRepo).should().findById(1L);
        BDDMockito.then(sala).should().desativarSala();
    }

    @Test
    @DisplayName("deve lançar exception ao tentar remover sala nao encontrada pelo id passado")
    void deveLancarExceptionAoTentarRemoverSalaNaoEncontrada(){
        BDDMockito.given(salaRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.removerSala(99L));
    }

    @Test
    @DisplayName("deve lançar exception ao remover sala com reserva cadastrada")
    void deveLancarExceptionAoTentarRemoverSalaComReserva(){
        var sala = new Sala(30);
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        BDDMockito.given(reservaRepo.existsBySalaId(1L)).willReturn(true);

        Assertions.assertThrows(ValidacaoException.class, () -> service.removerSala(1L));
    }

    @Test
    @DisplayName("deve remover sala quando for encontrada pelo e id passado e nao tiver reservas cadastradas")
    void deveRemoverSalaQuandoEncontradaENaoTiverReserva(){
        var sala = new Sala(30);
        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        BDDMockito.given(reservaRepo.existsBySalaId(1L)).willReturn(false);

        var mensagem = service.removerSala(1L);

        Assertions.assertEquals("Sala 1 foi removida.", mensagem);
        BDDMockito.then(salaRepo).should().findById(1L);
        BDDMockito.then(reservaRepo).should().existsBySalaId(1L);
        BDDMockito.then(salaRepo).should().delete(sala);
    }
}
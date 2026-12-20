package com.jptech.reservas.service;

import com.jptech.reservas.dto.ReservaRequest;
import com.jptech.reservas.dto.ReservaResponse;
import com.jptech.reservas.dto.SalaResponse;
import com.jptech.reservas.exception.NaoEncontradoException;
import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.model.StatusReserva;
import com.jptech.reservas.model.Usuario;
import com.jptech.reservas.repository.ReservaRepository;
import com.jptech.reservas.repository.SalaRepository;
import com.jptech.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ReservaServiceTest {

    @InjectMocks
    private ReservaService service;

    @Mock
    private ReservaRepository reservaRepo;

    @Mock
    private SalaRepository salaRepo;

    @Mock
    private UsuarioRepository usuarioRepo;

    @Test
    @DisplayName("deve lançar exception ao tentar reservar com uma sala nao encontrada pelo id passado")
    void deveLancarExceptionAoTentarReservarENaoEncontrarSala() {
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var dto = new ReservaRequest(1L, 99L, inicio, fim);

        BDDMockito.given(salaRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () -> service.reservar(dto));
    }

    @Test
    @DisplayName("deve lançar exception ao tentar reservar com um usuario nao encontrado pelo id passado")
    void deveLancarExceptionAoTentarReservarENaoEncontrarUsuario() {
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var dto = new ReservaRequest(99L, 1L, inicio, fim);
        var sala = Mockito.mock(Sala.class);

        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        BDDMockito.given(usuarioRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () -> service.reservar(dto));
    }

    @Test
    @DisplayName("deve lançar exception ao tentar reservar um sala com horario ocupado")
    void deveLancarExceptionAoTentarReservarHorarioOcupado() {
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var dto = new ReservaRequest(1L, 1L, inicio, fim);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.getId()).willReturn(1L);

        BDDMockito.given(sala.isAtiva()).willReturn(true);

        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        BDDMockito.given(reservaRepo.existeConflito(sala.getId(),
                        StatusReserva.CANCELADA, dto.fim(), dto.inicio()))
                        .willReturn(true);

        Assertions.assertThrows(ValidacaoException.class, () -> service.reservar(dto));
    }

    @Test
    @DisplayName("deve reservar uma sala quando sala e usuario forem encontrados pelo " +
            "id passado e estiver com horario solicitado livre")
    void deveReservarQuandoEncontrarSalaEUsuarioEHorarioLivre(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var dto = new ReservaRequest(1L, 1L, inicio, fim);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.getId()).willReturn(1L);
        BDDMockito.given(sala.isAtiva()).willReturn(true);

        var reserva = new Reserva(usuario, sala, inicio, fim);

        BDDMockito.given(salaRepo.findById(1L))
                .willReturn(Optional.of(sala));

        BDDMockito.given(usuarioRepo.findById(1L))
                .willReturn(Optional.of(usuario));

        BDDMockito.given(reservaRepo.existeConflito(sala.getId(),
                        StatusReserva.CANCELADA, dto.fim(), dto.inicio()))
                .willReturn(false);
        BDDMockito.given(reservaRepo.save(BDDMockito.any())).willReturn(reserva);

        var reservado = service.reservar(dto);

        Assertions.assertEquals(new ReservaResponse(reserva), reservado);
        BDDMockito.then(salaRepo).should().findById(1L);
        BDDMockito.then(usuarioRepo).should().findById(1L);
        BDDMockito.then(reservaRepo).should().existeConflito(sala.getId(),
                StatusReserva.CANCELADA, dto.fim(), dto.inicio());
        BDDMockito.then(reservaRepo).should().save(BDDMockito.any());
    }

    @Test
    @DisplayName("deve retorna uma lista paginada quando tiver reservas cadastradas")
    void deveListarReservasPaginadas() {
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);
        var pageable = PageRequest.of(0, 10);

        BDDMockito.given(sala.isAtiva()).willReturn(true);
        var reserva = new Reserva(usuario, sala, inicio, fim);

        Page<Reserva> page = new PageImpl<>(List.of(reserva), pageable, 1);

        BDDMockito.given(reservaRepo.findAll(pageable)).willReturn(page);

        var resultado = service.listarReservas(pageable);

        Assertions.assertEquals(1, resultado.getTotalElements());
        Assertions.assertEquals(new ReservaResponse(reserva), resultado.getContent().get(0));
        BDDMockito.then(reservaRepo).should().findAll(pageable);
    }

    @Test
    @DisplayName("deve retorna uma lista paginada vazia quando nao tiver reservas cadastradas")
    void deveRetornarPaginaVaziaQuandoNaoHaReservas() {
        var pageable = PageRequest.of(0, 10);
        Page<Reserva> pageVazia = Page.empty(pageable);

        BDDMockito.given(reservaRepo.findAll(pageable)).willReturn(pageVazia);

        var resultado = service.listarReservas(pageable);

        Assertions.assertTrue(resultado.isEmpty());
        Assertions.assertEquals(0, resultado.getTotalElements());
        BDDMockito.then(reservaRepo).should().findAll(pageable);
    }

    @Test
    @DisplayName("deve lançar exception quando a busca nao encontrar reserva com o id passado")
    void deveLancarExceptionQuandoReservaNaoFoiEncontrada(){
        BDDMockito.given(reservaRepo.findById(1L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.buscarReserva(1L));
    }

    @Test
    @DisplayName("deve retornar reserva encontrada pelo id passadi")
    void deveRetornarReservaQuandoFoiEncontrada(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(true);
        var reserva = new Reserva(usuario, sala, inicio, fim);

        BDDMockito.given(reservaRepo.findById(1L))
                .willReturn(Optional.of(reserva));

        var busca = service.buscarReserva(1L);

        Assertions.assertEquals(new ReservaResponse(reserva), busca);
        BDDMockito.then(reservaRepo).should().findById(1L);
    }

    @Test
    @DisplayName("deve lançar exception ao tentar cancelar reserva nao encontrada pelo id passado")
    void deveLancarExceptionAoTentarCancelarReservaNaoEncontrada(){
        BDDMockito.given(reservaRepo.findById(99L))
                .willReturn(Optional.empty());

        Assertions.assertThrows(NaoEncontradoException.class, () ->service.cancelarReserva(99L));
    }

    @Test
    @DisplayName("deve cancelar reserva encontrada pelo id passado")
    void deveCancelarReservaQuandoFoiEncontrada(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(true);
        var reserva = Mockito.spy(new Reserva(usuario, sala, inicio, fim));

        BDDMockito.given(reservaRepo.findById(1L))
                .willReturn(Optional.of(reserva));

        var cancelado = service.cancelarReserva(1L);

        Assertions.assertEquals(StatusReserva.CANCELADA, cancelado.status());
        BDDMockito.then(reservaRepo).should().findById(1L);
        BDDMockito.then(reserva).should().cancelarReserva();
    }
}
package com.jptech.reservas.validacao;

import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.model.StatusReserva;
import com.jptech.reservas.model.Usuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.mockito.Mockito;

import java.time.LocalDateTime;

public class ReservaTest {

    @Test
    void deveLancarExceptionAoTentarCriarReservaComSalaInativa(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(false);

        Assertions.assertThrows(ValidacaoException.class, () -> new Reserva(usuario, sala, inicio, fim));
    }

    @Test
    void deveLancarExceptionAoTentarCriarReservaFimAntesDoInicio(){
        var fim = LocalDateTime.now().plusDays(1);
        var inicio = fim.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(true);

        var e = Assertions.assertThrows(ValidacaoException.class, () -> new Reserva(usuario, sala, inicio, fim));
        Assertions.assertEquals("O fim deve ser depois do início", e.getMessage());
    }

    @Test
    void deveCriarReservaComSalaAtivaEInicioAntesDoFim(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(true);
        var reserva =  new Reserva(usuario, sala, inicio, fim);

        Assertions.assertEquals(StatusReserva.ATIVA, reserva.getStatus());
        Assertions.assertEquals(inicio, reserva.getInicio());
        Assertions.assertEquals(fim, reserva.getFim());
        Assertions.assertEquals(sala, reserva.getSala());
        Assertions.assertEquals(usuario, reserva.getUsuario());
    }
}


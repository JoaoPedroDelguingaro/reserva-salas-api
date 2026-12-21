package com.jptech.reservas.validacao;

import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.Sala;
import com.jptech.reservas.model.StatusReserva;
import com.jptech.reservas.model.Usuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.BDDMockito;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservaTest {

    private final LocalDate dia = LocalDate.now().plusDays(1);

    private Sala salaAtiva(Long id) {
        var sala = Mockito.mock(Sala.class);
        BDDMockito.given(sala.getId()).willReturn(id);
        BDDMockito.given(sala.isAtiva()).willReturn(true);
        return sala;
    }

    private Reserva reserva(Sala sala, String inicio, String fim) {
        return new Reserva(Mockito.mock(Usuario.class), sala,
                dia.atTime(LocalTime.parse(inicio)),
                dia.atTime(LocalTime.parse(fim)));
    }

    @ParameterizedTest(name = "nova {0} às {1}: conflita = {2}")
    @CsvSource({
            "11:00, 13:00, true",    // sobreposição parcial pelo fim
            "09:00, 11:00, true",    // sobreposição parcial pelo início
            "10:30, 11:30, true",    // nova dentro da existente
            "09:00, 13:00, true",    // nova contém a existente
            "10:00, 12:00, true",    // intervalo idêntico
            "12:00, 14:00, false",   // borda: começa quando a outra termina
            "08:00, 10:00, false"    // borda: termina quando a outra começa
    })
    @DisplayName("deve detectar conflito apenas quando os intervalos se sobrepõem de fato")
     void deveConflitarSomenteQuandoHaSobreposicao(String inicio, String fim, boolean esperado) {
        var sala = salaAtiva(1L);
        var existente = reserva(sala, "10:00", "12:00");
        var nova = reserva(sala, inicio, fim);

        Assertions.assertEquals(esperado, nova.conflitaCom(existente));
    }

    @Test
    @DisplayName("não deve conflitar quando a reserva existente está cancelada")
    void naoDeveConflitarQuandoExistenteCancelada() {
        var sala = salaAtiva(1L);
        var existente = reserva(sala, "10:00", "12:00");
        existente.cancelarReserva();
        var nova = reserva(sala, "11:00", "13:00");

        Assertions.assertFalse(nova.conflitaCom(existente));
    }

    @Test
    @DisplayName("não deve conflitar quando as salas são diferentes")
    void naoDeveConflitarEmSalasDiferentes() {
        var existente = reserva(salaAtiva(1L), "10:00", "12:00");
        var nova = reserva(salaAtiva(2L), "11:00", "13:00");

        Assertions.assertFalse(nova.conflitaCom(existente));
    }

    @Test
    @DisplayName("o conflito deve ser simétrico: A conflita com B e B conflita com A")
    void conflitoDeveSerSimetrico() {
        var sala = salaAtiva(1L);
        var a = reserva(sala, "10:00", "12:00");
        var b = reserva(sala, "11:00", "13:00");

        Assertions.assertEquals(a.conflitaCom(b), b.conflitaCom(a));
    }


    @Test
    @DisplayName("deve lançar exception ao tentar criar reserva com sala inativa")
    void deveLancarExceptionAoTentarCriarReservaComSalaInativa(){
        var inicio = LocalDateTime.now().plusDays(1);
        var fim = inicio.plusHours(2);
        var sala = Mockito.mock(Sala.class);
        var usuario = Mockito.mock(Usuario.class);

        BDDMockito.given(sala.isAtiva()).willReturn(false);

        Assertions.assertThrows(ValidacaoException.class, () -> new Reserva(usuario, sala, inicio, fim));
    }

    @Test
    @DisplayName("deve lançar exception ao tentar criar reserva com inicio depois do fim")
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
    @DisplayName("deve criar reserva ativa com sala ativa e inicio antes do fim")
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
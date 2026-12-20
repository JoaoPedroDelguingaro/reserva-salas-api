package com.jptech.reservas.validacao;

import com.jptech.reservas.exception.ValidacaoException;
import com.jptech.reservas.model.Sala;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class SalaTest {

    @Test
    void deveCriarSalaComCapacidadeValida(){
        var sala = new Sala(30);

        Assertions.assertEquals(30, sala.getCapacidade());
        Assertions.assertTrue(sala.isAtiva());
    }


    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10000})
    void deveNaoCriarSalaComCapacidadeInvalida(Integer capacidade){
        var e = Assertions.assertThrows(ValidacaoException.class, () -> new Sala(capacidade));

        Assertions.assertEquals("A capacidade deve ser positiva", e.getMessage());
    }
}
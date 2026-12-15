package com.jptech.reservas.model;

import com.jptech.reservas.exception.ValidacaoException;
import jakarta.persistence.*;

@Entity
@Table(name = "salas")
public class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    //identificador

    private Integer capacidade;     //limite de pessoa na sala, deve ser positivo

    private boolean ativa;      //salas inativas nao recebem novas reservas

    public Sala(Integer capacidade) {
        validaCapacidade(capacidade);
        this.capacidade = capacidade;
        this.ativa = true;
    }

    private void validaCapacidade(int valor) {
        if (valor <= 0) {
            throw new ValidacaoException("A capacidade deve ser positiva");
        }
    }

    protected Sala() {
    } // O JPA exige um construtor sem argumentos


    public Long getId() {
        return id;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void desativarSala() {
        if (!this.ativa) {
            throw new ValidacaoException("A sala ja está desativada");
        }
        this.ativa = false;
    }

    public void reativarSala() {
        if (this.ativa) {
            throw new ValidacaoException("A sala ja está ativa");
        }
        this.ativa = true;
    }

    public boolean isAtiva() {
        return ativa;
    }
}


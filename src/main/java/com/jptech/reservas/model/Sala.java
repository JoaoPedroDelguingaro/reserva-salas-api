package com.jptech.reservas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "salas")
public class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer capacidade;

    private boolean ativa;

    public Sala(Integer capacidade, boolean ativa) {
        this.capacidade = capacidade;
        this.ativa = ativa;
    }

    protected Sala(){}

}


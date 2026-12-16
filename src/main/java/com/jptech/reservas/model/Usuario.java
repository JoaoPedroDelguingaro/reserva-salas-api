package com.jptech.reservas.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    //identificador

    private String nome;    //nome para a listagem

    public Usuario(String nome){
        this.nome = nome;
    }

    protected Usuario(){} // O JPA exige um construtor sem argumentos

    public void atualizar(String nome){
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}


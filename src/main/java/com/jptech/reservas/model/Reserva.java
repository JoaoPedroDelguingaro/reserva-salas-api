package com.jptech.reservas.model;

import com.jptech.reservas.exception.ValidacaoException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    //identificador

    // LAZY: sala e usuário só são carregados do banco quando forem realmente usados
    // evitando consultas extras ao listar muitas reservas.
    @ManyToOne(fetch = FetchType.LAZY)
    private Usuario usuario;   //quem fez a reserva

    @ManyToOne(fetch = FetchType.LAZY)
    private Sala sala;   //qual sala foi reservada

    private LocalDateTime inicio;     //quando incia a reserva

    private LocalDateTime fim;   //quando finaliza a reserva

    @Enumerated(EnumType.STRING)
    private StatusReserva status;     //marcar reservas ativas e canceladas mantendo histórico

    public Reserva(Usuario usuario, Sala sala, LocalDateTime inicio, LocalDateTime fim) {
        if(!sala.isAtiva()){    //salas inativas não podem fazer reservas
            throw new ValidacaoException("Esta sala não pode fazer novas reservas");
        }

        if (!fim.isAfter(inicio)) { // inicio deve ser antes do fim
            throw new ValidacaoException("O fim deve ser depois do início");
        }

        this.usuario = usuario;
        this.sala = sala;
        this.inicio = inicio;
        this.fim = fim;
        this.status = StatusReserva.ATIVA;
    }

    protected Reserva(){}   // O JPA exige um construtor sem argumentos

    public boolean conflitaCom(Reserva outra){
        if(this.status == StatusReserva.CANCELADA || outra.status == StatusReserva.CANCELADA){
            return false;    //reservas canceladas não conflitam
        }

        if(!this.sala.getId().equals(outra.sala.getId())){
            return false;    //salas diferentes não conflitam
        }
        return this.inicio.isBefore(outra.fim)       // eu começo antes de a outra terminar
                && outra.inicio.isBefore(this.fim);     // a outra começa antes de eu terminar
    }

    public void cancelarReserva(){
        if (this.status == StatusReserva.CANCELADA) {
            throw new ValidacaoException("A reserva já está cancelada");
        }
        //Evita cancelamento de reserva ja cancelada
        //Cancela reserva ativa
        this.status = StatusReserva.CANCELADA;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public StatusReserva getStatus() {
        return status;
    }
}


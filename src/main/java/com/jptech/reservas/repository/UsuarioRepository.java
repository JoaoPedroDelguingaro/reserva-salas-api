package com.jptech.reservas.repository;

import com.jptech.reservas.model.Reserva;
import com.jptech.reservas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findAllByOrderByIdAsc();

}

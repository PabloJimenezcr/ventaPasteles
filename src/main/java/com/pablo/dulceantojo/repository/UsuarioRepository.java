package com.pablo.dulceantojo.repository;

import com.pablo.dulceantojo.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByCorreo(String correo);
    Optional<Usuario> findByTokenActivacion(String tokenActivacion);
    boolean existsByUsername(String username);
    boolean existsByCorreo(String correo);
}

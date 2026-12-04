package com.pablo.dulceantojo.service;

import com.pablo.dulceantojo.domain.Usuario;
import com.pablo.dulceantojo.dto.RegistroForm;
import java.util.List;

public interface UsuarioService {
    void registrar(RegistroForm formulario);
    boolean activarCuenta(String token);
    List<Usuario> listarTodos();
    Usuario buscar(Integer id);
    void actualizarDesdeAdmin(Integer id, String nombre, String apellidos, String correo, String rol);
    void cambiarEstado(Integer id);
    void eliminar(Integer id);
}

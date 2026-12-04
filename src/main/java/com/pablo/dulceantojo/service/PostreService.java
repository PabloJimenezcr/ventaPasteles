package com.pablo.dulceantojo.service;

import com.pablo.dulceantojo.domain.Postre;
import java.util.List;

public interface PostreService {
    List<Postre> listarTodos();
    List<Postre> listarActivos();
    Postre buscar(Integer id);
    Postre guardar(Postre postre);
    void eliminar(Integer id);
}

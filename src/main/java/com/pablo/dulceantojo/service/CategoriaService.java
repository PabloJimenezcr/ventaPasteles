package com.pablo.dulceantojo.service;

import com.pablo.dulceantojo.domain.CategoriaPostre;
import java.util.List;

public interface CategoriaService {
    List<CategoriaPostre> listarTodas();
    List<CategoriaPostre> listarActivas();
    CategoriaPostre buscar(Integer id);
    CategoriaPostre guardar(CategoriaPostre categoria);
    void eliminar(Integer id);
}

package com.pablo.dulceantojo.service.impl;

import com.pablo.dulceantojo.domain.CategoriaPostre;
import com.pablo.dulceantojo.repository.CategoriaPostreRepository;
import com.pablo.dulceantojo.service.CategoriaService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {
    private final CategoriaPostreRepository repositorio;
    public CategoriaServiceImpl(CategoriaPostreRepository repositorio) { this.repositorio = repositorio; }
    public List<CategoriaPostre> listarTodas() { return repositorio.findAll(); }
    public List<CategoriaPostre> listarActivas() { return repositorio.findByActivoTrueOrderByNombreAsc(); }
    public CategoriaPostre buscar(Integer id) { return repositorio.findById(id).orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada")); }
    public CategoriaPostre guardar(CategoriaPostre categoria) { return repositorio.save(categoria); }
    public void eliminar(Integer id) {
        CategoriaPostre categoria = buscar(id);
        categoria.setActivo(false);
        repositorio.save(categoria);
    }
}

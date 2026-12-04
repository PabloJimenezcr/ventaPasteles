package com.pablo.dulceantojo.service.impl;

import com.pablo.dulceantojo.domain.Postre;
import com.pablo.dulceantojo.repository.PostreRepository;
import com.pablo.dulceantojo.service.PostreService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PostreServiceImpl implements PostreService {
    private final PostreRepository repositorio;
    public PostreServiceImpl(PostreRepository repositorio) { this.repositorio = repositorio; }
    public List<Postre> listarTodos() { return repositorio.findAll(); }
    public List<Postre> listarActivos() { return repositorio.findByActivoTrueOrderByNombreAsc(); }
    public Postre buscar(Integer id) { return repositorio.findById(id).orElseThrow(() -> new IllegalArgumentException("Postre no encontrado")); }
    public Postre guardar(Postre postre) { return repositorio.save(postre); }
    public void eliminar(Integer id) {
        Postre postre = buscar(id);
        postre.setActivo(false);
        repositorio.save(postre);
    }
}

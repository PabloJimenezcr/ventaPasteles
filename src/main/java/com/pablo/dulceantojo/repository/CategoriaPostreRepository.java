package com.pablo.dulceantojo.repository;

import com.pablo.dulceantojo.domain.CategoriaPostre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaPostreRepository extends JpaRepository<CategoriaPostre, Integer> {
    List<CategoriaPostre> findByActivoTrueOrderByNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
}

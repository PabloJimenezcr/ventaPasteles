package com.pablo.dulceantojo.dto;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class CarritoCompra implements Serializable {
    private final Map<Integer, Integer> cantidades = new LinkedHashMap<>();
    public Map<Integer, Integer> getCantidades() { return cantidades; }
    public void agregar(Integer idPostre, int cantidad) {
        cantidades.merge(idPostre, cantidad, Integer::sum);
    }
    public void actualizar(Integer idPostre, int cantidad) {
        if (cantidad <= 0) cantidades.remove(idPostre);
        else cantidades.put(idPostre, cantidad);
    }
    public void eliminar(Integer idPostre) { cantidades.remove(idPostre); }
    public void vaciar() { cantidades.clear(); }
    public boolean estaVacio() { return cantidades.isEmpty(); }
}

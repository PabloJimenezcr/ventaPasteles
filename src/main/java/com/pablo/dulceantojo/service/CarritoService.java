package com.pablo.dulceantojo.service;

import com.pablo.dulceantojo.domain.Postre;
import com.pablo.dulceantojo.dto.CarritoCompra;
import com.pablo.dulceantojo.dto.LineaCarrito;
import com.pablo.dulceantojo.dto.ResumenCarrito;
import com.pablo.dulceantojo.repository.PostreRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class CarritoService {
    private final PostreRepository postres;
    @Value("${dulce.iva:13}") private BigDecimal porcentajeIva;
    @Value("${dulce.costo-envio:1500}") private BigDecimal costoEnvio;

    public CarritoService(PostreRepository postres) { this.postres = postres; }

    public ResumenCarrito resumir(CarritoCompra carrito) {
        List<LineaCarrito> lineas = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        var iterator = carrito.getCantidades().entrySet().iterator();
        while (iterator.hasNext()) {
            var entrada = iterator.next();
            Postre postre = postres.findById(entrada.getKey()).orElse(null);
            if (postre == null || !postre.isActivo()) { iterator.remove(); continue; }
            int cantidad = entrada.getValue();
            BigDecimal linea = postre.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            lineas.add(new LineaCarrito(postre, cantidad, linea));
            subtotal = subtotal.add(linea);
        }
        BigDecimal impuesto = subtotal.multiply(porcentajeIva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal envio = lineas.isEmpty() ? BigDecimal.ZERO : costoEnvio;
        BigDecimal total = subtotal.add(impuesto).add(envio);
        return new ResumenCarrito(lineas, subtotal, impuesto, envio, total);
    }

    public void agregar(CarritoCompra carrito, Integer idPostre, int cantidad) {
        Postre postre = postres.findById(idPostre).orElseThrow(() -> new IllegalArgumentException("El postre no existe."));
        if (!postre.isActivo()) throw new IllegalArgumentException("Este postre no está disponible.");
        int nuevaCantidad = carrito.getCantidades().getOrDefault(idPostre, 0) + cantidad;
        if (cantidad < 1 || nuevaCantidad > postre.getExistencias()) throw new IllegalArgumentException("No hay existencias suficientes.");
        carrito.agregar(idPostre, cantidad);
    }

    public void actualizar(CarritoCompra carrito, Integer idPostre, int cantidad) {
        if (cantidad <= 0) { carrito.eliminar(idPostre); return; }
        Postre postre = postres.findById(idPostre).orElseThrow(() -> new IllegalArgumentException("El postre no existe."));
        if (cantidad > postre.getExistencias()) throw new IllegalArgumentException("La cantidad supera las existencias disponibles.");
        carrito.actualizar(idPostre, cantidad);
    }
}

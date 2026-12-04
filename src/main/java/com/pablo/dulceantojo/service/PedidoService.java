package com.pablo.dulceantojo.service;

import com.pablo.dulceantojo.domain.*;
import com.pablo.dulceantojo.dto.*;
import com.pablo.dulceantojo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    private final PostreRepository postres;
    private final CarritoService carritoService;

    public PedidoService(PedidoRepository pedidos, PostreRepository postres, CarritoService carritoService) {
        this.pedidos = pedidos; this.postres = postres; this.carritoService = carritoService;
    }

    @Transactional
    public Pedido confirmar(Usuario usuario, CarritoCompra carrito) {
        if (carrito.estaVacio()) throw new IllegalArgumentException("El carrito está vacío.");
        ResumenCarrito resumen = carritoService.resumir(carrito);
        if (resumen.lineas().isEmpty()) throw new IllegalArgumentException("No hay productos disponibles en el carrito.");
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setSubtotal(resumen.subtotal());
        pedido.setImpuesto(resumen.impuesto());
        pedido.setEnvio(resumen.envio());
        pedido.setTotal(resumen.total());
        pedido.setEstado("Activo");
        for (LineaCarrito linea : resumen.lineas()) {
            Postre postre = postres.findById(linea.postre().getIdPostre()).orElseThrow();
            if (postre.getExistencias() < linea.cantidad()) throw new IllegalArgumentException("Las existencias de " + postre.getNombre() + " cambiaron. Actualice el carrito.");
            postre.setExistencias(postre.getExistencias() - linea.cantidad());
            postres.save(postre);
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setPrecioHistorico(postre.getPrecio());
            detalle.setCantidad(linea.cantidad());
            pedido.getDetalles().add(detalle);
        }
        Pedido guardado = pedidos.save(pedido);
        carrito.vaciar();
        return guardado;
    }
}

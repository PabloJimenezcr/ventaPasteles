package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.domain.Usuario;
import com.pablo.dulceantojo.dto.CarritoCompra;
import com.pablo.dulceantojo.repository.UsuarioRepository;
import com.pablo.dulceantojo.service.CarritoService;
import com.pablo.dulceantojo.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {
    private static final String CLAVE_CARRITO = "carritoCompra";
    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final UsuarioRepository usuarios;
    public CarritoController(CarritoService carritoService, PedidoService pedidoService, UsuarioRepository usuarios) {
        this.carritoService = carritoService; this.pedidoService = pedidoService; this.usuarios = usuarios;
    }
    private CarritoCompra obtenerCarrito(HttpSession session) {
        CarritoCompra carrito = (CarritoCompra) session.getAttribute(CLAVE_CARRITO);
        if (carrito == null) { carrito = new CarritoCompra(); session.setAttribute(CLAVE_CARRITO, carrito); }
        return carrito;
    }
    @GetMapping public String ver(HttpSession session, Model model) {
        model.addAttribute("resumen", carritoService.resumir(obtenerCarrito(session)));
        return "carrito/listado";
    }
    @PostMapping("/agregar/{id}") public String agregar(@PathVariable Integer id, @RequestParam(defaultValue = "1") int cantidad,
        HttpSession session, RedirectAttributes flash) {
        try { carritoService.agregar(obtenerCarrito(session), id, cantidad); flash.addFlashAttribute("mensaje", "Postre agregado al carrito."); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/postres/catalogo";
    }
    @PostMapping("/actualizar") public String actualizar(@RequestParam Integer idPostre, @RequestParam int cantidad,
        HttpSession session, RedirectAttributes flash) {
        try { carritoService.actualizar(obtenerCarrito(session), idPostre, cantidad); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/carrito";
    }
    @PostMapping("/eliminar/{id}") public String eliminar(@PathVariable Integer id, HttpSession session) {
        obtenerCarrito(session).eliminar(id); return "redirect:/carrito";
    }
    @PostMapping("/confirmar") public String confirmar(HttpSession session, Authentication authentication, RedirectAttributes flash) {
        try {
            Usuario usuario = usuarios.findByUsername(authentication.getName()).orElseThrow();
            var pedido = pedidoService.confirmar(usuario, obtenerCarrito(session));
            flash.addFlashAttribute("pedidoCreado", pedido.getIdPedido());
            return "redirect:/pedidos/mis-pedidos";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage()); return "redirect:/carrito";
        }
    }
}

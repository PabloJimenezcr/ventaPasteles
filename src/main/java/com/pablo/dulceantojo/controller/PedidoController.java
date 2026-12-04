package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.repository.PedidoRepository;
import com.pablo.dulceantojo.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository pedidos;
    private final UsuarioRepository usuarios;
    public PedidoController(PedidoRepository pedidos, UsuarioRepository usuarios) { this.pedidos = pedidos; this.usuarios = usuarios; }
    @GetMapping("/mis-pedidos")
    public String misPedidos(Authentication authentication, Model model) {
        var usuario = usuarios.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("pedidos", pedidos.findByUsuario_IdUsuarioOrderByFechaDesc(usuario.getIdUsuario()));
        return "pedidos/listado";
    }
}

package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.domain.Usuario;
import com.pablo.dulceantojo.repository.RolRepository;
import com.pablo.dulceantojo.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarios;
    private final RolRepository roles;
    public UsuarioController(UsuarioService usuarios, RolRepository roles) { this.usuarios = usuarios; this.roles = roles; }
    @GetMapping public String listar(Model model) { model.addAttribute("usuarios", usuarios.listarTodos()); return "usuarios/listado"; }
    @GetMapping("/editar/{id}") public String editar(@PathVariable Integer id, Model model) {
        Usuario usuario = usuarios.buscar(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", roles.findAll());
        model.addAttribute("rolActual", usuario.getRoles().stream().findFirst().map(r -> r.getNombre()).orElse("CLIENTE"));
        return "usuarios/formulario";
    }
    @PostMapping("/guardar") public String guardar(@RequestParam Integer idUsuario, @RequestParam String nombre,
        @RequestParam String apellidos, @RequestParam String correo, @RequestParam String rol, RedirectAttributes flash) {
        usuarios.actualizarDesdeAdmin(idUsuario, nombre, apellidos, correo, rol);
        flash.addFlashAttribute("mensaje", "Usuario actualizado."); return "redirect:/usuarios";
    }
    @PostMapping("/estado/{id}") public String estado(@PathVariable Integer id, RedirectAttributes flash) { usuarios.cambiarEstado(id); flash.addFlashAttribute("mensaje", "Estado del usuario actualizado."); return "redirect:/usuarios"; }
    @PostMapping("/eliminar/{id}") public String eliminar(@PathVariable Integer id, RedirectAttributes flash) { usuarios.eliminar(id); flash.addFlashAttribute("mensaje", "Usuario eliminado."); return "redirect:/usuarios"; }
}

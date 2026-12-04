package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.dto.RegistroForm;
import com.pablo.dulceantojo.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AutenticacionController {
    private final UsuarioService usuarioService;
    public AutenticacionController(UsuarioService usuarioService) { this.usuarioService = usuarioService; }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        if (!model.containsAttribute("registroForm")) model.addAttribute("registroForm", new RegistroForm());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute RegistroForm registroForm,
                            BindingResult resultado, RedirectAttributes redirectAttributes, Model model) {
        if (resultado.hasErrors()) return "auth/registro";
        try {
            usuarioService.registrar(registroForm);
            redirectAttributes.addFlashAttribute("mensaje", "Registro guardado. Revise su correo para activar la cuenta.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/registro";
        }
    }

    @GetMapping("/registro/activar")
    public String activar(@RequestParam String token, RedirectAttributes redirectAttributes) {
        boolean activada = usuarioService.activarCuenta(token);
        redirectAttributes.addFlashAttribute("mensaje", activada ? "Su cuenta fue activada. Ya puede iniciar sesión." : "El enlace de activación no es válido o ya fue utilizado.");
        return "redirect:/login";
    }
}

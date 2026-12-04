package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {
    private final PostreService postreService;
    public InicioController(PostreService postreService) { this.postreService = postreService; }
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("postres", postreService.listarActivos().stream().limit(4).toList());
        return "index";
    }
    @GetMapping("/acceso_denegado")
    public String accesoDenegado() { return "acceso-denegado"; }
}

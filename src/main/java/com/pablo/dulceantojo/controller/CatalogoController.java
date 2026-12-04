package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.service.CategoriaService;
import com.pablo.dulceantojo.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/postres/catalogo")
public class CatalogoController {
    private final PostreService postres;
    private final CategoriaService categorias;
    public CatalogoController(PostreService postres, CategoriaService categorias) { this.postres = postres; this.categorias = categorias; }
    @GetMapping
    public String catalogo(Model model) {
        model.addAttribute("postres", postres.listarActivos());
        model.addAttribute("categorias", categorias.listarActivas());
        return "catalogo/listado";
    }
}

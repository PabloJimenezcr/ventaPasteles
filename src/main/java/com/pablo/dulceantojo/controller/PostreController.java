package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.domain.Postre;
import com.pablo.dulceantojo.service.CategoriaService;
import com.pablo.dulceantojo.service.PostreService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/postres")
public class PostreController {
    private final PostreService postres;
    private final CategoriaService categorias;
    public PostreController(PostreService postres, CategoriaService categorias) { this.postres = postres; this.categorias = categorias; }
    @GetMapping public String listar(Model model) { model.addAttribute("postres", postres.listarTodos()); return "admin/postres"; }
    @GetMapping("/nuevo") public String nuevo(Model model) { model.addAttribute("postre", new Postre()); model.addAttribute("categorias", categorias.listarActivas()); return "admin/postre-form"; }
    @GetMapping("/editar/{id}") public String editar(@PathVariable Integer id, Model model) { model.addAttribute("postre", postres.buscar(id)); model.addAttribute("categorias", categorias.listarActivas()); return "admin/postre-form"; }
    @PostMapping("/guardar") public String guardar(@Valid @ModelAttribute Postre postre, BindingResult resultado,
                          @RequestParam Integer categoriaId, Model model, RedirectAttributes flash) {
        postre.setCategoria(categorias.buscar(categoriaId));
        if (resultado.hasErrors()) { model.addAttribute("categorias", categorias.listarActivas()); return "admin/postre-form"; }
        postres.guardar(postre); flash.addFlashAttribute("mensaje", "Postre guardado correctamente."); return "redirect:/postres";
    }
    @PostMapping("/eliminar/{id}") public String eliminar(@PathVariable Integer id, RedirectAttributes flash) { postres.eliminar(id); flash.addFlashAttribute("mensaje", "Postre desactivado."); return "redirect:/postres"; }
}

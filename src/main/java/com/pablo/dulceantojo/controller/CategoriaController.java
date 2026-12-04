package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.domain.CategoriaPostre;
import com.pablo.dulceantojo.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService categorias;
    public CategoriaController(CategoriaService categorias) { this.categorias = categorias; }
    @GetMapping public String listar(Model model) { model.addAttribute("categorias", categorias.listarTodas()); return "categorias/listado"; }
    @GetMapping("/nueva") public String nueva(Model model) { model.addAttribute("categoria", new CategoriaPostre()); return "categorias/formulario"; }
    @GetMapping("/editar/{id}") public String editar(@PathVariable Integer id, Model model) { model.addAttribute("categoria", categorias.buscar(id)); return "categorias/formulario"; }
    @PostMapping("/guardar") public String guardar(@Valid @ModelAttribute CategoriaPostre categoria, BindingResult resultado, Model model, RedirectAttributes flash) {
        if (resultado.hasErrors()) return "categorias/formulario";
        categorias.guardar(categoria); flash.addFlashAttribute("mensaje", "Categoría guardada correctamente."); return "redirect:/categorias";
    }
    @PostMapping("/eliminar/{id}") public String eliminar(@PathVariable Integer id, RedirectAttributes flash) { categorias.eliminar(id); flash.addFlashAttribute("mensaje", "Categoría desactivada."); return "redirect:/categorias"; }
}

package com.pablo.dulceantojo.controller;

import com.pablo.dulceantojo.repository.PostreRepository;
import com.pablo.dulceantojo.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@Controller
@RequestMapping("/consultas")
public class ConsultasController {
    private final PostreRepository postres;
    private final CategoriaService categorias;
    public ConsultasController(PostreRepository postres, CategoriaService categorias) { this.postres = postres; this.categorias = categorias; }
    @GetMapping("/postres")
    public String consultas(@RequestParam(required = false) String tipo,
                            @RequestParam(required = false) Integer categoria,
                            @RequestParam(required = false) BigDecimal minimo,
                            @RequestParam(required = false) BigDecimal maximo,
                            Model model) {
        model.addAttribute("categorias", categorias.listarActivas());
        model.addAttribute("tipo", tipo == null ? "" : tipo);
        if ("categoria".equals(tipo) && categoria != null) model.addAttribute("resultados", postres.findByActivoTrueAndCategoria_IdCategoriaOrderByNombreAsc(categoria));
        if ("precio".equals(tipo) && minimo != null && maximo != null && minimo.compareTo(maximo) <= 0) model.addAttribute("resultados", postres.buscarDisponiblesPorPrecio(minimo, maximo));
        return "consultas/postres";
    }
    @GetMapping("/reporte")
    public String reporte(Model model) { model.addAttribute("reporte", postres.reporteVentasPorPostre()); return "consultas/reporte"; }
}

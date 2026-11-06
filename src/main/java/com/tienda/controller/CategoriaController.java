
package com.tienda.controller;

import com.tienda.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequiredArgsConstructor
@RequestMapping ("/categoria") //En esta clase van a estar los métodos que satisfacen todas las consultas que comienzan con "/cateogria" en los URLS
public class CategoriaController {
    //Se enlaza un objeto CategoriaService
    private final CategoriaService categoriaService;
    
    @GetMapping ("/listado")
    public String listado(Model model) {
        var categorias = categoriaService.getCategorias(false); //quiero gestionar todas las categorias, las activas y las inactivas
        model.addAttribute("categorias", categorias);
        model.addAttribute("totalCategorias", categorias.size());
        return "categoria/listado";
    }
}

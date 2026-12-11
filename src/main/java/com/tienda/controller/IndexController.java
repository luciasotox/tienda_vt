package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    //Se enlaza un objeto ProductoService
    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    //http://localhost/
    //Get se usa para enviar info que no altera la base de datos. 
    @GetMapping("/")
    public String listado(Model model) {
        var productos = productoService.getProductos(true); //quiero gestionar los activos
        model.addAttribute("productos", productos);
        var categorias = categoriaService.getCategorias(true); //quiero gestionar las categorias activas
        model.addAttribute("categorias", categorias);
        return "index";
    }
}

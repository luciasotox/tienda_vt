package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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

    //http://localhost/consultas/{id}
    @GetMapping("/consultas/{idCategoria}")
    public String listado(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        model.addAttribute("idCategoriaActual", idCategoria);
        var categoriaOptional = categoriaService.getCategoria(idCategoria);
        if (categoriaOptional.isEmpty()) {
            //no existe la categoria / no hay productos asociados a esa categoria.
            model.addAttribute("productos", java.util.Collections.EMPTY_LIST);
        } else {
            var productos = categoriaOptional.get().getProductos();
            model.addAttribute("productos", productos);
 
        }
        var categorias = categoriaService.getCategorias(true); //quiero gestionar las categorias activas
        model.addAttribute("categorias", categorias);
        return "index";
    }

    
}

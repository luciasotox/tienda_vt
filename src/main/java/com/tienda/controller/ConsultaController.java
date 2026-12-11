package com.tienda.controller;

import com.tienda.domain.Producto;
import com.tienda.domain.Categoria;
import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/consultas") //En esta clase van a estar los métodos que satisfacen todas las consultas que comienzan con "/consultas" en los URLS
public class ConsultaController {

    //Se enlaza un objeto ProductoService
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    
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

    //http://localhost/consultas/listado
    //Get se usa para enviar info que no altera la base de datos. 
    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false); //quiero gestionar todas las productos, las activas y las inactivas
        model.addAttribute("productos", productos);
        return "consultas/listado";
    }
    
    //ruta de la consulta
    @PostMapping("/consulta")
    public String consulta(
            @RequestParam() double precioInf,
            @RequestParam() double precioSup,
            @RequestParam() int tipo,
            Model model) {
        var productos = productoService.consulta(precioInf, precioSup, tipo);
        model.addAttribute("productos", productos);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        return "consultas/listado";
    }

    //Tarea 2
    //Se agregan las categorias activas al modelo para mostrarlas en el formulario
    @ModelAttribute("categorias")
    public List<Categoria> categorias() {
        return categoriaService.getCategorias(true);
    }

    //ruta de la consulta JPQL por categoria
    @PostMapping("/consultaCategoria")
    public String consultaPorCategoria(
            @RequestParam() Integer idCategoria,
            Model model) {
        var productos = productoService.consultaJPQLPorCategoria(idCategoria);
        model.addAttribute("productos", productos);
        model.addAttribute("idCategoriaSeleccionada", idCategoria);
        return "consultas/listado";
    }

}

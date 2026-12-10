package com.tienda.controller;

import com.tienda.domain.Producto;
import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/producto") //En esta clase van a estar los métodos que satisfacen todas las consultas que comienzan con "/cateogria" en los URLS
public class ProductoController {

    //Se enlaza un objeto ProductoService
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final MessageSource messageSource; //para acceder al archivo de mensajes de internalizacion en codigo java

    //http://localhost/producto/listado
    //Get se usa para enviar info que no altera la base de datos. 
    @GetMapping("/listado")
    public String listado(Model model) {
        var productos = productoService.getProductos(false); //quiero gestionar todas las productos, las activas y las inactivas
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        var categorias = categoriaService.getCategorias(false); //quiero gestionar todas las categorias, las activas y las inactivas
        model.addAttribute("categorias", categorias);
        return "producto/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Producto producto,
            BindingResult bindingResult,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) { //si se detecto un problema en la validacion del objeto con binding result > error
            titulo = "error";
            mensaje = "producto.error04";
        } else {
            try {
                productoService.save(producto, imagenFile);
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "producto.error04";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/producto/listado";
    }

    @PostMapping("/eliminar")
    public String guardar(@RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "mensaje.eliminado";
        try {
            productoService.delete(idProducto);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "producto.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "producto.error02";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "producto.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/producto/listado";
    }
}

package com.tienda.service;

import com.tienda.domain.Producto;
import com.tienda.repository.ProductoRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j //es para hacer log (mostrar error, etc)
@Service
@RequiredArgsConstructor
public class ProductoService {

    //Como conectamos producto service con repository? 
    //Se enlaza un objeto ProductoRepository
    private final ProductoRepository productoRepository;
    private final FirebaseStorageService firebaseStorageService;

    //método - transaccion - pedir a la base de datos la lista de productos
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activo) {
        if (activo) { //Si solo quiero los registros de las productos activas
            return productoRepository.findByActivoTrue();
        } else { //Quiero todas las productos
            return productoRepository.findAll();
        }
    }

    //método - transaccion - pedir a la base de datos una producto
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto); //busca un ID producto y lo devuelve si lo encuentra.

    }

    //Si el ID producto está vacio: se inserta, si tiene algo: se actualiza
    @Transactional
    public void save(Producto producto, MultipartFile imagenFile) {
        producto = productoRepository.save(producto);
        if (imagenFile != null && !imagenFile.isEmpty()) { //si nos pasaron un archivo, entonces vamos a guardar la foto de la categoría en la siguiente línea
            try {
                String rutaImagen = firebaseStorageService.uploadImage(imagenFile, "producto", producto.getIdProducto());
                producto.setRutaImagen(rutaImagen);
                productoRepository.save(producto);
            } catch (IOException e) {
                log.warn("No se puedo subir la imagen de la producto: " + producto.getIdProducto());
            }
        }
    }

    //Se valida si el idProducto está en la tabla, si es asi se elimina (o sea método borrar)
    @Transactional
    public void delete(Integer idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("La categoría no existe: " + idProducto);
        }
        try {
            productoRepository.deleteById(idProducto); //operacion eliminar
            productoRepository.flush(); //flush guarda la operacion y la manda a la sabe de datos. 
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría, tiene datos asociados");
        }
    }

    //método - transaccion - pedir a la base de datos la lista de productos
    @Transactional(readOnly = true)
    public List<Producto> consulta(double precioInf, double precioSup, int tipo) {
        switch (tipo) {
            case 1:
                return productoRepository.findByPrecioBetweenOrderByPrecioAsc(precioInf, precioSup);
            case 2:
                return productoRepository.consultaJPQL(precioInf, precioSup);
            case 3:
                return productoRepository.consultaSQL(precioInf, precioSup);
            default:
                break;
        }
        return null;
    }

    //Tarea #2 - Consultar x categoría
    //método - transaccion - pedir a la base de datos los productos de una categoria
    @Transactional(readOnly = true)
    public List<Producto> consultaJPQLPorCategoria(Integer idCategoria) {
        return productoRepository.consultaJPQLPorCategoria(idCategoria);
    }

}

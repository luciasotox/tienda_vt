package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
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
public class CategoriaService {

    //Como conectamos categoria service con repository? 
    //Se enlaza un objeto CategoriaRepository
    private final CategoriaRepository categoriaRepository;
    private final FirebaseStorageService firebaseStorageService;

    //método - transaccion - pedir a la base de datos la lista de categorias
    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(boolean activo) {
        if (activo) { //Si solo quiero los registros de las categorias activas
            return categoriaRepository.findByActivoTrue();
        } else { //Quiero todas las categorias
            return categoriaRepository.findAll();
        }
    }

    //método - transaccion - pedir a la base de datos una categoria
    @Transactional(readOnly = true)
    public Optional<Categoria> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria); //busca un ID categoria y lo devuelve si lo encuentra.

    }

    //Si el ID categoria está vacio: se inserta, si tiene algo: se actualiza
    @Transactional
    public void save(Categoria categoria, MultipartFile imagenFile) {
        categoria = categoriaRepository.save(categoria);
        if (imagenFile != null && !imagenFile.isEmpty()) { //si nos pasaron un archivo, entonces vamos a guardar la foto de la categoría en la siguiente línea
            try {
                String rutaImagen = firebaseStorageService.uploadImage(imagenFile, "categoria", categoria.getIdCategoria());
                categoria.setRutaImagen(rutaImagen);
                categoriaRepository.save(categoria);
            } catch (IOException e) {
                log.warn("No se puedo subir la imagen de la categoria: " + categoria.getIdCategoria());
            }
        }
    }

    //Se valida si el idCategoria está en la tabla, si es asi se elimina (o sea método borrar)
    @Transactional
    public void delete(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría no existe: " + idCategoria);
        }
        try {
            categoriaRepository.deleteById(idCategoria); //operacion eliminar
            categoriaRepository.flush(); //flush guarda la operacion y la manda a la sabe de datos. 
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría, tiene datos asociados");
        }

    }

}

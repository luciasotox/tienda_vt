
package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class CategoriaService {
    
    //Como conectamos categoria service con repository? 
    //Se enlaza un objeto CategoriaRepository
    private final CategoriaRepository categoriaRepository;
    
    //método - transaccion - pedir a la base de datos
    @Transactional(readOnly=true)
    public List<Categoria> getCategorias(boolean activo) {
        if(activo) { //Si solo quiero los registros de las categorias activas
            return categoriaRepository.findByActivoTrue();
        } else { //Quiero todas las categorias
            return categoriaRepository.findAll();
        }
    }
    
}

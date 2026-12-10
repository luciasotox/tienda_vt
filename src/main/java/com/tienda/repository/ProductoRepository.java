package com.tienda.repository;

import com.tienda.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    
    //Se crea una consulta "derivada" para recurar los registros de las productos ACTIVAS
    public List<Producto> findByActivoTrue();
    
    //Se crea una consulta "derivada" para recurar los registros de las productos ACTIVOs de una categoria especifica
    public List<Producto> findByCategoriaIdCategoriaAndActivoTrueOrderByDescripcionAsc(Integer idCategoria);
    
}
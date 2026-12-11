package com.tienda.repository;

import com.tienda.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    
    //Se crea una consulta "derivada" para recurar los registros de las productos ACTIVAS
    public List<Producto> findByActivoTrue();
    
    //Se crea una consulta "derivada" para recurar los registros de las productos ACTIVOS de una categoria especifica
    public List<Producto> findByCategoriaIdCategoriaAndActivoTrueOrderByDescripcionAsc(Integer idCategoria);
    
    //CONSULTAS 3 tipos
    //Clase 6 y 7

    
    //Se crea una consulta "derivada" para recurar los productos que están dentro de un rango de precios, ordenado por precio asc
    public List<Producto> findByPrecioBetweenOrderByPrecioAsc(double precioInf, double precioSup);
    
    //Solucion si quiero portabilidad y que se conecte a cualquier BD
    //Se crea una consulta "JPQL" para recurar los productos que están dentro de un rango de precios, ordenado por precio asc
    //Para hacer la consulta JPQL usamos Query y se importa. 
    @Query(value="SELECT p FROM Producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaJPQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);
    
    
    //Solucion si quiero desempeño o no preocuparme para diferente motores de BDs
    //Se crea una consulta "SQL" para recurar los productos que están dentro de un rango de precios, ordenado por precio asc
    //esta sentencia se traslada a l BD y se ejecuta en el motor de la BD
    //P en minuscula porque la tabla es minúscula en la BD, no se consulta en la entidad de este código
    @Query(nativeQuery=true, 
            value="SELECT * FROM producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaSQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);
    
    
    //Práctica #2 - Consultar la categoria
    //Se crea una consulta "JPQL" para recuperar los productos activos de una categoria, ordenados por descripcion
    @Query(value="SELECT p FROM Producto p WHERE p.categoria.idCategoria = :idCategoria AND p.activo = true ORDER BY p.descripcion ASC")
    public List<Producto> consultaJPQLPorCategoria(@Param("idCategoria") Integer idCategoria);
    
}

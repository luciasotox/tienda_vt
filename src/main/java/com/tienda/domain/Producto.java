package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "producto")

public class Producto implements Serializable { //necesitan embiarse los datos entre flujos, red, de este sistema x eso serializable. 

    private static final long serialVersionUID = 1L; //los objetos de tipo producto van a comenzar a emviarse y se les asigna un valo (1).

    //Las anotaciones van arriba de cada atributo de la BD
    @Id //el atributo es primary key en la BD
    @GeneratedValue(strategy = GenerationType.IDENTITY) //los valores vienen de la BD no los vamos a agregar nosotoros (por ser auto incrementable)
    @Column(name = "id_producto") //documentacion
    private Integer idProducto;
    //private Integer idCategoria; Ya no se usa, está dentro del objeto categoría 

    @Column(length = 50, nullable = false, unique = true)
    @NotBlank
    @Size(max = 50)
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String detalle;

    @Column(precision = 12, scale = 2)
    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    private BigDecimal precio; //para guardar valores monetarios

    @NotNull
    @Min(value=0)
    private Integer existencias;

    @Column(length = 1024)
    @Size(max = 1024)
    private String rutaImagen;

    @Column(nullable = false)
    private boolean activo = true;
    
    //esto jala la información de la categoría que el producto tiene como objeto. 
    @ManyToOne
    @JoinColumn(name="id_categoria")
    private Categoria categoria;
 
}

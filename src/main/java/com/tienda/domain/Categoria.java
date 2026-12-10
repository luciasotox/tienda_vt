package com.tienda.domain;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name="categoria")
public class Categoria implements Serializable { //necesitan embiarse los datos entre flujos, red, de este sistema x eso serializable. 
    private static final long serialVersionUID = 1L; //los objetos de tipo categoria van a comenzar a emviarse y se les asigna un valo (1).
    
    //Las anotaciones van arriba de cada atributo de la BD
    
    @Id //el atributo es primary key en la BD
    @GeneratedValue (strategy = GenerationType.IDENTITY) //los valores vienen de la BD no los vamos a agregar nosotoros (por ser auto incrementable)
    @Column(name="id_categoria") //documentacion
    private Integer idCategoria;
        
    @Column(length=50,nullable=false, unique=true)
    @NotBlank
    @Size(max=50)
    private String descripcion;
    
    @Column(length=1021)
    @Size(max=1024)
    private String rutaImagen;
    
    @Column(nullable=false)
    private boolean activo = true;
    
    @OneToMany(mappedBy="categoria")
    private List<Producto> productos;
    
}

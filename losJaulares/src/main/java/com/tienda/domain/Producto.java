package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "producto")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    // Código visible en la "Vista del producto"
    @Column(nullable = false, unique = true, length = 20)
    @NotBlank(message = "El código no puede estar vacío.")
    @Size(max = 20, message = "El código no puede tener más de 20 caracteres.")
    private String codigo;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "La descripción no puede estar vacía.")
    @Size(max = 50, message = "La descripción no puede tener más de 50 caracteres.")
    private String descripcion;

    // Opción que se muestra en las pestañas de la categoría (ej: Carnes, Pescado)
    @Column(length = 30)
    @Size(max = 30, message = "La subcategoría no puede tener más de 30 caracteres.")
    private String subcategoria;

    // Texto de la pestaña "Descripción"
    @Column(columnDefinition = "TEXT")
    private String detalle;

    // Texto de la pestaña "Características": una característica por línea
    @Column(columnDefinition = "TEXT")
    private String caracteristicas;

    @Column(precision = 12, scale = 2)
    @NotNull(message = "El precio no puede estar vacío.")
    @DecimalMin(value = "0.01", inclusive = true, message = "El precio debe ser mayor a 0.")
    private BigDecimal precio;

    @NotNull(message = "El campo de existencias no puede estar vacío.")
    @Min(value = 0, message = "Las existencias deben ser un número mayor o igual a 0.")
    private Integer existencias;

    @Column(name = "ruta_imagen", length = 1024)
    private String rutaImagen;

    // Los productos destacados se muestran en la página de inicio
    @Column(nullable = false)
    private boolean destacado = false;

    @Column(nullable = false)
    private boolean activo = true;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    /* Devuelve las características como lista (una por línea) para la vista */
    public List<String> getListaCaracteristicas() {
        List<String> lista = new ArrayList<>();
        if (caracteristicas != null) {
            for (String linea : caracteristicas.split("\\R")) {
                if (!linea.isBlank()) {
                    lista.add(linea.trim());
                }
            }
        }
        return lista;
    }

    /* Imagen a mostrar: la del producto o, si no tiene, el ícono de su categoría */
    public String getImagenMostrar() {
        if (rutaImagen != null && !rutaImagen.isBlank()) {
            return rutaImagen;
        }
        if (categoria != null && categoria.getRutaImagen() != null && !categoria.getRutaImagen().isBlank()) {
            return categoria.getRutaImagen();
        }
        return "/img/iconos/sin-imagen.png";
    }

    public boolean isAgotado() {
        return existencias == null || existencias <= 0;
    }
}

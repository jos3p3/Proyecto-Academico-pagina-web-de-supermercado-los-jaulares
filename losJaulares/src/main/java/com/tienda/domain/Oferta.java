package com.tienda.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "oferta")
public class Oferta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_oferta")
    private Integer idOferta;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(nullable = false, length = 50)
    @NotBlank(message = "El título no puede estar vacío.")
    @Size(max = 50, message = "El título no puede tener más de 50 caracteres.")
    private String titulo;

    @Column(length = 150)
    @Size(max = 150, message = "La descripción no puede tener más de 150 caracteres.")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @NotNull(message = "Debe indicar el tipo de oferta.")
    private TipoOferta tipo;

    // Solo aplica para las ofertas de tipo DESCUENTO
    @Min(value = 1, message = "El porcentaje debe estar entre 1 y 99.")
    @Max(value = 99, message = "El porcentaje debe estar entre 1 y 99.")
    private Integer porcentaje;

    // Si es nula, la oferta no vence
    @Column(name = "fecha_fin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activo = true;

    public boolean isDescuento() {
        return tipo == TipoOferta.DESCUENTO;
    }

    public boolean isDosPorUno() {
        return tipo == TipoOferta.DOS_POR_UNO;
    }

    /* Precio regular del producto (el que aparece tachado) */
    public BigDecimal getPrecioRegular() {
        return producto == null || producto.getPrecio() == null ? BigDecimal.ZERO : producto.getPrecio();
    }

    /* Precio unitario con la oferta aplicada */
    public BigDecimal getPrecioOferta() {
        BigDecimal precio = getPrecioRegular();
        if (isDescuento() && porcentaje != null) {
            return precio.multiply(BigDecimal.valueOf(100L - porcentaje))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return precio;
    }

    /* Texto corto de la oferta: "50%" o "2x1" */
    public String getEtiqueta() {
        if (isDosPorUno()) {
            return "2x1";
        }
        return porcentaje == null ? "" : porcentaje + "%";
    }

    public boolean isVigente() {
        return activo && (fechaFin == null || !fechaFin.isBefore(LocalDate.now()));
    }
}

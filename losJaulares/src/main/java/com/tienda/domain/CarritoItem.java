package com.tienda.domain;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/* Línea del carrito de compras (no se persiste: el carrito vive en la sesión) */
@Getter
@AllArgsConstructor
public class CarritoItem {

    private Producto producto;
    private int cantidad;
    // Precio unitario con descuento (si aplica)
    private BigDecimal precioUnitario;
    // Total de la línea; en las ofertas 2x1 se paga solo la mitad de las unidades
    private BigDecimal subtotal;
    // Total de la línea sin ofertas, para calcular el ahorro
    private BigDecimal subtotalRegular;
    private Oferta oferta;

    public BigDecimal getAhorro() {
        return subtotalRegular.subtract(subtotal);
    }
}

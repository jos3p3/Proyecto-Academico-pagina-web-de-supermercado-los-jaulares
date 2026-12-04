package com.tienda.domain;

/* Estados de la barra de seguimiento de "Mis pedidos" */
public enum EstadoPedido {
    CONFIRMADO,
    PREPARANDO,
    ENVIANDO,
    ENTREGADO,
    CANCELADO;

    // Pasos que se dibujan en la barra de progreso
    public static final EstadoPedido[] PASOS = {CONFIRMADO, PREPARANDO, ENVIANDO, ENTREGADO};

    public boolean isFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }
}

package com.tienda.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido")
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entrega", nullable = false, length = 20)
    private TipoEntrega tipoEntrega;

    @Column(length = 50)
    private String provincia;

    @Column(length = 50)
    private String canton;

    @Column(length = 50)
    private String distrito;

    @Column(name = "direccion_facturacion", length = 255)
    private String direccionFacturacion;

    @Column(length = 75)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private MetodoPago metodoPago;

    @Column(name = "titular_tarjeta", length = 75)
    private String titularTarjeta;

    // Por seguridad solo se guardan los últimos 4 dígitos de la tarjeta
    @Column(name = "tarjeta_ultimos4", length = 4)
    private String tarjetaUltimos4;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.CONFIRMADO;

    // El detalle se guarda y elimina junto con el pedido
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    public void agregarDetalle(DetallePedido detalle) {
        detalle.setPedido(this);
        detalles.add(detalle);
    }

    public int getCantidadItems() {
        return detalles == null ? 0 : detalles.stream().mapToInt(DetallePedido::getCantidad).sum();
    }

    /* Índice del paso alcanzado en la barra (0 a 3); -1 si está cancelado */
    public int getPasoActual() {
        return estado == EstadoPedido.CANCELADO ? -1 : estado.ordinal();
    }

    public boolean isCancelable() {
        return estado == EstadoPedido.CONFIRMADO || estado == EstadoPedido.PREPARANDO;
    }

    public long getMinutosTranscurridos() {
        return fecha == null ? 0 : Math.max(0, Duration.between(fecha, LocalDateTime.now()).toMinutes());
    }

    public long getHorasTranscurridas() {
        return getMinutosTranscurridos() / 60;
    }

    public long getDiasTranscurridos() {
        return getMinutosTranscurridos() / (60 * 24);
    }
}

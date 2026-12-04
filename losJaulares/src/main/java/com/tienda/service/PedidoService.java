package com.tienda.service;

import com.tienda.domain.CarritoItem;
import com.tienda.domain.DatosPago;
import com.tienda.domain.DetallePedido;
import com.tienda.domain.EstadoPedido;
import com.tienda.domain.MetodoPago;
import com.tienda.domain.Pedido;
import com.tienda.domain.Producto;
import com.tienda.domain.TipoEntrega;
import com.tienda.domain.Usuario;
import com.tienda.repository.PedidoRepository;
import com.tienda.repository.ProductoRepository;
import com.tienda.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    // Pestaña "Pedidos" y pestaña "Pedidos anteriores"
    public static final List<EstadoPedido> ESTADOS_ACTIVOS
            = List.of(EstadoPedido.CONFIRMADO, EstadoPedido.PREPARANDO, EstadoPedido.ENVIANDO);
    public static final List<EstadoPedido> ESTADOS_ANTERIORES
            = List.of(EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO);

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Pedido> getPedidosActivos(String username) {
        return getPedidosUsuario(username, ESTADOS_ACTIVOS);
    }

    @Transactional(readOnly = true)
    public List<Pedido> getPedidosAnteriores(String username) {
        return getPedidosUsuario(username, ESTADOS_ANTERIORES);
    }

    private List<Pedido> getPedidosUsuario(String username, List<EstadoPedido> estados) {
        return usuarioRepository.findByUsername(username)
                .map(u -> pedidoRepository.findByUsuario_IdUsuarioAndEstadoInOrderByFechaDesc(u.getIdUsuario(), estados))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<Pedido> getPedidos() {
        return pedidoRepository.findAllByOrderByFechaDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> getPedido(Integer idPedido) {
        return pedidoRepository.findById(idPedido);
    }

    /* "Proceder con la compra": crea el pedido, su detalle y rebaja las existencias */
    @Transactional
    public Pedido crearPedido(String username, List<CarritoItem> items, DatosPago datos) {
        if (items == null || items.isEmpty()) {
            throw new NegocioException("carrito.vacio");
        }
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new NegocioException("usuario.error01"));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setTipoEntrega(datos.getTipoEntrega());
        if (datos.getTipoEntrega() == TipoEntrega.DOMICILIO) {
            pedido.setProvincia(datos.getProvincia());
            pedido.setCanton(datos.getCanton());
            pedido.setDistrito(datos.getDistrito());
        }
        pedido.setCorreo(datos.getCorreo());
        pedido.setMetodoPago(datos.getMetodoPago());
        if (datos.getMetodoPago() == MetodoPago.TARJETA) {
            String digitos = datos.getNumeroTarjeta() == null ? "" : datos.getNumeroTarjeta().replaceAll("\\D", "");
            pedido.setTarjetaUltimos4(digitos.length() >= 4 ? digitos.substring(digitos.length() - 4) : null);
            pedido.setTitularTarjeta(datos.getTitularTarjeta());
        }
        String direccion = Stream.of(datos.getDistritoFacturacion(), datos.getCiudad(), datos.getCodigoPostal())
                .filter(v -> v != null && !v.isBlank())
                .map(String::trim)
                .collect(Collectors.joining(", "));
        pedido.setDireccionFacturacion(direccion.isBlank() ? null : direccion);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        for (CarritoItem item : items) {
            Producto producto = productoRepository.findById(item.getProducto().getIdProducto())
                    .orElseThrow(() -> new NegocioException("carrito.error.producto"));
            if (!producto.isActivo() || producto.getExistencias() < item.getCantidad()) {
                throw new NegocioException("carrito.error.existencias", producto.getDescripcion(), producto.getExistencias());
            }
            producto.setExistencias(producto.getExistencias() - item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            detalle.setSubtotal(item.getSubtotal());
            pedido.agregarDetalle(detalle);

            subtotal = subtotal.add(item.getSubtotalRegular());
            total = total.add(item.getSubtotal());
        }
        pedido.setSubtotal(subtotal);
        pedido.setTotal(total);
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        return pedidoRepository.save(pedido);
    }

    /* "Cancelar orden" desde Mis pedidos: solo el dueño y mientras no se haya enviado */
    @Transactional
    public void cancelar(Integer idPedido, String username) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .filter(p -> p.getUsuario().getUsername().equals(username))
                .orElseThrow(() -> new NegocioException("pedido.error.noExiste"));
        if (!pedido.isCancelable()) {
            throw new NegocioException("pedido.error.noCancelable");
        }
        devolverExistencias(pedido);
        pedido.setEstado(EstadoPedido.CANCELADO);
    }

    /* Mantenimiento (ADMIN): avanzar el estado del pedido */
    @Transactional
    public void cambiarEstado(Integer idPedido, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new NegocioException("pedido.error.noExiste"));
        if (pedido.getEstado() == nuevoEstado) {
            return;
        }
        if (pedido.getEstado().isFinal()) {
            throw new NegocioException("pedido.error.final");
        }
        if (nuevoEstado == EstadoPedido.CANCELADO) {
            devolverExistencias(pedido);
        }
        pedido.setEstado(nuevoEstado);
    }

    /* Mantenimiento (ADMIN): eliminar el pedido y su detalle */
    @Transactional
    public void delete(Integer idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new NegocioException("pedido.error.noExiste"));
        if (!pedido.getEstado().isFinal()) {
            devolverExistencias(pedido);
        }
        pedidoRepository.delete(pedido);
    }

    private void devolverExistencias(Pedido pedido) {
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setExistencias(producto.getExistencias() + detalle.getCantidad());
        }
    }
}

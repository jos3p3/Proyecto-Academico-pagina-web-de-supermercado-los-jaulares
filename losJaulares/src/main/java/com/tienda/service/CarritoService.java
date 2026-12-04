package com.tienda.service;

import com.tienda.domain.CarritoItem;
import com.tienda.domain.Oferta;
import com.tienda.domain.Producto;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/*
 * Carrito de compras guardado en la sesión del navegador (idProducto -> cantidad).
 * Los precios se calculan en cada consulta para aplicar las ofertas vigentes.
 */
@Service
@RequiredArgsConstructor
public class CarritoService {

    public static final String ATRIBUTO_SESION = "carrito";

    private final ProductoService productoService;
    private final OfertaService ofertaService;

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> getContenido(HttpSession session) {
        Object valor = session.getAttribute(ATRIBUTO_SESION);
        if (valor instanceof Map) {
            return (Map<Integer, Integer>) valor;
        }
        Map<Integer, Integer> contenido = new LinkedHashMap<>();
        session.setAttribute(ATRIBUTO_SESION, contenido);
        return contenido;
    }

    /* Agrega unidades de un producto y devuelve la cantidad que quedó en el carrito */
    public int agregar(HttpSession session, Integer idProducto, int cantidad) {
        Producto producto = productoService.getProducto(idProducto)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new NegocioException("carrito.error.producto"));
        if (producto.isAgotado()) {
            throw new NegocioException("carrito.error.agotado", producto.getDescripcion());
        }
        Map<Integer, Integer> contenido = getContenido(session);
        int nuevaCantidad = contenido.getOrDefault(idProducto, 0) + Math.max(1, cantidad);
        if (nuevaCantidad > producto.getExistencias()) {
            contenido.put(idProducto, producto.getExistencias());
            session.setAttribute(ATRIBUTO_SESION, contenido);
            throw new NegocioException("carrito.error.existencias", producto.getDescripcion(), producto.getExistencias());
        }
        contenido.put(idProducto, nuevaCantidad);
        session.setAttribute(ATRIBUTO_SESION, contenido);
        return nuevaCantidad;
    }

    /* Cambia la cantidad (botones - y +). Con cantidad 0 se elimina la línea */
    public void modificar(HttpSession session, Integer idProducto, int cantidad) {
        Map<Integer, Integer> contenido = getContenido(session);
        if (!contenido.containsKey(idProducto)) {
            return;
        }
        if (cantidad <= 0) {
            contenido.remove(idProducto);
        } else {
            Producto producto = productoService.getProducto(idProducto)
                    .orElseThrow(() -> new NegocioException("carrito.error.producto"));
            if (cantidad > producto.getExistencias()) {
                contenido.put(idProducto, Math.max(producto.getExistencias(), 0));
                session.setAttribute(ATRIBUTO_SESION, contenido);
                throw new NegocioException("carrito.error.existencias", producto.getDescripcion(), producto.getExistencias());
            }
            contenido.put(idProducto, cantidad);
        }
        session.setAttribute(ATRIBUTO_SESION, contenido);
    }

    public void eliminar(HttpSession session, Integer idProducto) {
        Map<Integer, Integer> contenido = getContenido(session);
        contenido.remove(idProducto);
        session.setAttribute(ATRIBUTO_SESION, contenido);
    }

    public void vaciar(HttpSession session) {
        session.removeAttribute(ATRIBUTO_SESION);
    }

    /* Total de unidades, para el contador del encabezado */
    public int getCantidadTotal(HttpSession session) {
        if (session == null || !(session.getAttribute(ATRIBUTO_SESION) instanceof Map)) {
            return 0;
        }
        return getContenido(session).values().stream().mapToInt(Integer::intValue).sum();
    }

    public List<CarritoItem> getItems(HttpSession session) {
        Map<Integer, Integer> contenido = getContenido(session);
        if (contenido.isEmpty()) {
            return List.of();
        }
        Map<Integer, Oferta> ofertas = ofertaService.getMapaOfertasVigentes();
        Map<Integer, Producto> productos = productoService.getProductosPorIds(contenido.keySet()).stream()
                .collect(Collectors.toMap(Producto::getIdProducto, Function.identity()));
        List<CarritoItem> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> linea : contenido.entrySet()) {
            Producto producto = productos.get(linea.getKey());
            if (producto != null && producto.isActivo() && linea.getValue() > 0) {
                items.add(crearItem(producto, linea.getValue(), ofertas.get(producto.getIdProducto())));
            }
        }
        return items;
    }

    /* Aplica la oferta: DESCUENTO cambia el precio unitario; 2x1 cobra la mitad de las unidades */
    public static CarritoItem crearItem(Producto producto, int cantidad, Oferta oferta) {
        BigDecimal precio = producto.getPrecio();
        BigDecimal subtotalRegular = precio.multiply(BigDecimal.valueOf(cantidad));
        BigDecimal precioUnitario = precio;
        BigDecimal subtotal = subtotalRegular;
        if (oferta != null && oferta.isDescuento()) {
            precioUnitario = oferta.getPrecioOferta();
            subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        } else if (oferta != null && oferta.isDosPorUno()) {
            int unidadesPagadas = cantidad - (cantidad / 2);
            subtotal = precio.multiply(BigDecimal.valueOf(unidadesPagadas));
        }
        return new CarritoItem(producto, cantidad, precioUnitario, subtotal, subtotalRegular, oferta);
    }

    public BigDecimal getSubtotal(List<CarritoItem> items) {
        return items.stream().map(CarritoItem::getSubtotalRegular).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getDescuento(List<CarritoItem> items) {
        return items.stream().map(CarritoItem::getAhorro).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotal(List<CarritoItem> items) {
        return items.stream().map(CarritoItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

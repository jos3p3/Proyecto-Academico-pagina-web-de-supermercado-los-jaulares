package com.tienda.controller;

import com.tienda.domain.CarritoItem;
import com.tienda.domain.DatosPago;
import com.tienda.domain.MetodoPago;
import com.tienda.domain.Pedido;
import com.tienda.domain.TipoEntrega;
import com.tienda.service.CarritoService;
import com.tienda.service.NegocioException;
import com.tienda.service.PedidoService;
import com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Pantalla "Información de pago" / "Confirmación de compra" */
@Controller
@RequiredArgsConstructor
@RequestMapping("/pago")
public class PagoController {

    public static final List<String> PROVINCIAS = List.of(
            "San José", "Alajuela", "Cartago", "Heredia", "Guanacaste", "Puntarenas", "Limón");

    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @Value("${app.tienda.nombre}")
    private String tiendaNombre;

    @Value("${app.tienda.direccion}")
    private String tiendaDireccion;

    @GetMapping("/informacion")
    public String informacion(HttpSession session, Principal principal, Model model,
            RedirectAttributes redirectAttributes) {
        var items = carritoService.getItems(session);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", mensaje("carrito.vacio"));
            return "redirect:/carrito/listado";
        }
        DatosPago datosPago = new DatosPago();
        usuarioService.getUsuarioPorUsername(principal.getName()).ifPresent(u -> {
            datosPago.setCorreo(u.getCorreo());
            if (u.getPrimerNombre() != null) {
                datosPago.setTitularTarjeta(u.getNombreCompleto());
            }
        });
        cargarModelo(model, items, datosPago, Map.of());
        return "pago/informacion";
    }

    /* "Proceder con la compra" */
    @PostMapping("/procesar")
    public String procesar(@Valid DatosPago datosPago, BindingResult bindingResult,
            HttpSession session, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        var items = carritoService.getItems(session);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", mensaje("carrito.vacio"));
            return "redirect:/carrito/listado";
        }
        validarDatos(datosPago, bindingResult);
        if (bindingResult.hasErrors()) {
            Map<String, String> errores = new LinkedHashMap<>();
            for (FieldError fe : bindingResult.getFieldErrors()) {
                errores.putIfAbsent(fe.getField(), messageSource.getMessage(fe, LocaleContextHolder.getLocale()));
            }
            cargarModelo(model, items, datosPago, errores);
            model.addAttribute("error", mensaje("pago.error.datos"));
            return "pago/informacion";
        }
        try {
            Pedido pedido = pedidoService.crearPedido(principal.getName(), items, datosPago);
            carritoService.vaciar(session);
            redirectAttributes.addFlashAttribute("compraExitosa", pedido.getIdPedido());
            return "redirect:/pedido/mis-pedidos";
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
            return "redirect:/carrito/listado";
        }
    }

    private void cargarModelo(Model model, List<CarritoItem> items, DatosPago datosPago, Map<String, String> errores) {
        model.addAttribute("datosPago", datosPago);
        model.addAttribute("errores", errores);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", carritoService.getSubtotal(items));
        model.addAttribute("descuento", carritoService.getDescuento(items));
        model.addAttribute("total", carritoService.getTotal(items));
        model.addAttribute("provincias", PROVINCIAS);
        model.addAttribute("tiendaNombre", tiendaNombre);
        model.addAttribute("tiendaDireccion", tiendaDireccion);
    }

    /* Reglas que dependen de las opciones elegidas (envío y método de pago) */
    private void validarDatos(DatosPago datos, BindingResult br) {
        if (datos.getTipoEntrega() == TipoEntrega.DOMICILIO) {
            requerido(datos.getProvincia(), "provincia", br);
            requerido(datos.getCanton(), "canton", br);
            requerido(datos.getDistrito(), "distrito", br);
        }
        if (datos.getMetodoPago() == MetodoPago.TARJETA) {
            String numero = datos.getNumeroTarjeta() == null ? "" : datos.getNumeroTarjeta().replaceAll("[\\s-]", "");
            if (!numero.matches("\\d{13,19}") || !luhn(numero)) {
                br.rejectValue("numeroTarjeta", "pago.error.tarjeta", "Número de tarjeta inválido");
            }
            if (!vencimientoValido(datos.getVencimiento())) {
                br.rejectValue("vencimiento", "pago.error.vencimiento", "Fecha de vencimiento inválida");
            }
            if (datos.getCvc() == null || !datos.getCvc().trim().matches("\\d{3,4}")) {
                br.rejectValue("cvc", "pago.error.cvc", "CVC inválido");
            }
            requerido(datos.getTitularTarjeta(), "titularTarjeta", br);
        }
    }

    private void requerido(String valor, String campo, BindingResult br) {
        if (valor == null || valor.isBlank()) {
            br.rejectValue(campo, "pago.error.requerido", "Campo requerido");
        }
    }

    /* Algoritmo de Luhn: valida el dígito verificador de la tarjeta */
    private boolean luhn(String numero) {
        int suma = 0;
        boolean duplicar = false;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = numero.charAt(i) - '0';
            if (duplicar) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }

    /* Formato MM/YY y que no esté vencida */
    private boolean vencimientoValido(String vencimiento) {
        if (vencimiento == null || !vencimiento.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return false;
        }
        String[] partes = vencimiento.trim().split("/");
        YearMonth fecha = YearMonth.of(2000 + Integer.parseInt(partes[1]), Integer.parseInt(partes[0]));
        return !fecha.isBefore(YearMonth.now());
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

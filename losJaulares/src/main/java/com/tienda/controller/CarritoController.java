package com.tienda.controller;

import com.tienda.service.CarritoService;
import com.tienda.service.NegocioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final MessageSource messageSource;

    /* Pantalla "Carrito" */
    @GetMapping("/listado")
    public String listado(HttpSession session, Model model) {
        var items = carritoService.getItems(session);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", carritoService.getSubtotal(items));
        model.addAttribute("descuento", carritoService.getDescuento(items));
        model.addAttribute("total", carritoService.getTotal(items));
        return "carrito/listado";
    }

    /* Botón "Agregar" de las tarjetas, "Comprar producto" y "Comprar oferta" */
    @PostMapping("/agregar")
    public String agregar(@RequestParam("idProducto") Integer idProducto,
            @RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
            @RequestParam(value = "destino", required = false) String destino,
            HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        try {
            carritoService.agregar(session, idProducto, cantidad);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("carrito.agregado"));
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        if ("carrito".equals(destino)) {
            return "redirect:/carrito/listado";
        }
        return "redirect:" + GlobalControllerAdvice.rutaAnterior(request, "/");
    }

    /* Botones - y + de cada producto */
    @PostMapping("/modificar")
    public String modificar(@RequestParam("idProducto") Integer idProducto,
            @RequestParam("cantidad") Integer cantidad,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            carritoService.modificar(session, idProducto, cantidad);
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        return "redirect:/carrito/listado";
    }

    /* Ícono de basurero */
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        carritoService.eliminar(session, idProducto);
        redirectAttributes.addFlashAttribute("todoOk", mensaje("carrito.eliminado"));
        return "redirect:/carrito/listado";
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

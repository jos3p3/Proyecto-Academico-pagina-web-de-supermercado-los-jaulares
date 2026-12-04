package com.tienda.controller;

import com.tienda.domain.EstadoPedido;
import com.tienda.domain.Pedido;
import com.tienda.service.NegocioException;
import com.tienda.service.PedidoService;
import java.math.BigDecimal;
import java.security.Principal;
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
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final MessageSource messageSource;

    /* Pantalla "Mis órdenes": pestañas Pedidos / Pedidos anteriores */
    @GetMapping("/mis-pedidos")
    public String misPedidos(@RequestParam(value = "tab", defaultValue = "actuales") String tab,
            Principal principal, Model model) {
        boolean anteriores = "anteriores".equals(tab);
        model.addAttribute("tab", anteriores ? "anteriores" : "actuales");
        model.addAttribute("pedidos", anteriores
                ? pedidoService.getPedidosAnteriores(principal.getName())
                : pedidoService.getPedidosActivos(principal.getName()));
        model.addAttribute("pasos", EstadoPedido.PASOS);
        return "pedido/mis-pedidos";
    }

    /* "Cancelar orden" */
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam("idPedido") Integer idPedido, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cancelar(idPedido, principal.getName());
            redirectAttributes.addFlashAttribute("todoOk", mensaje("pedido.cancelado", idPedido));
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        return "redirect:/pedido/mis-pedidos";
    }

    /* ---------------- Mantenimiento de pedidos (ADMIN) ---------------- */
    @GetMapping("/listado")
    public String listado(Model model) {
        var pedidos = pedidoService.getPedidos();
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("totalVentas", pedidos.stream()
                .filter(p -> p.getEstado() != EstadoPedido.CANCELADO)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("estados", EstadoPedido.values());
        return "pedido/listado";
    }

    @PostMapping("/estado")
    public String estado(@RequestParam("idPedido") Integer idPedido, @RequestParam("estado") EstadoPedido estado,
            RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cambiarEstado(idPedido, estado);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.actualizado"));
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        return "redirect:/pedido/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idPedido") Integer idPedido, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.delete(idPedido);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.eliminado"));
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        return "redirect:/pedido/listado";
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

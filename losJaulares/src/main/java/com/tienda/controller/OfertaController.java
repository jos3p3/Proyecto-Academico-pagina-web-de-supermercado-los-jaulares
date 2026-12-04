package com.tienda.controller;

import com.tienda.domain.Oferta;
import com.tienda.domain.TipoOferta;
import com.tienda.service.OfertaService;
import com.tienda.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Mantenimiento (CRUD) de ofertas - rol ADMIN */
@Controller
@RequiredArgsConstructor
@RequestMapping("/oferta")
public class OfertaController {

    private final OfertaService ofertaService;
    private final ProductoService productoService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var ofertas = ofertaService.getOfertas();
        model.addAttribute("ofertas", ofertas);
        model.addAttribute("totalOfertas", ofertas.size());
        model.addAttribute("totalVigentes", ofertas.stream().filter(Oferta::isVigente).count());
        model.addAttribute("productos", productoService.getProductos(false));
        model.addAttribute("tipos", TipoOferta.values());
        return "oferta/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Oferta oferta, BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "oferta.error04";
        } else {
            try {
                ofertaService.save(oferta);
            } catch (IllegalArgumentException e) {
                titulo = "error";
                mensaje = "oferta.error04";
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "oferta.error05";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/oferta/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idOferta") Integer idOferta, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            ofertaService.delete(idOferta);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            detalle = "oferta.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            detalle = "oferta.error02";
        } catch (Exception e) {
            titulo = "error";
            detalle = "oferta.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, LocaleContextHolder.getLocale()));
        return "redirect:/oferta/listado";
    }
}

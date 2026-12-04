package com.tienda.controller;

import com.tienda.service.MensajeService;
import com.tienda.service.NegocioException;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Pantallas "Soporte", "FAQ", "Chat", "Redes sociales" y "Política de privacidad" */
@Controller
@RequiredArgsConstructor
public class SoporteController {

    private final MensajeService mensajeService;
    private final MessageSource messageSource;

    @Value("${app.soporte.telefono}")
    private String telefonoSoporte;

    @GetMapping("/soporte")
    public String soporte(Model model) {
        model.addAttribute("telefonoSoporte", telefonoSoporte);
        return "soporte/soporte";
    }

    @GetMapping("/soporte/faq")
    public String faq() {
        return "soporte/faq";
    }

    @GetMapping("/soporte/redes")
    public String redes() {
        return "soporte/redes";
    }

    @GetMapping("/politicas")
    public String politicas() {
        return "soporte/politicas";
    }

    @GetMapping("/soporte/chat")
    public String chat(Principal principal, Model model) {
        model.addAttribute("mensajes", mensajeService.getMensajes(principal.getName()));
        return "soporte/chat";
    }

    @PostMapping("/soporte/chat")
    public String enviar(@RequestParam("texto") String texto, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            mensajeService.enviar(principal.getName(), texto, LocaleContextHolder.getLocale());
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage(e.getCodigo(), e.getArgumentos(), LocaleContextHolder.getLocale()));
        }
        return "redirect:/soporte/chat";
    }
}

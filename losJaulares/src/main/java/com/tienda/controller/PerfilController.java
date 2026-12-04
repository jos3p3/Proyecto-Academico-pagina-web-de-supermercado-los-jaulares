package com.tienda.controller;

import com.tienda.service.NegocioException;
import com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Pantallas "Ajustes", "Perfil" e "Idioma" */
@Controller
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/ajustes")
    public String ajustes() {
        return "perfil/ajustes";
    }

    @GetMapping("/idioma")
    public String idioma() {
        return "perfil/idioma";
    }

    @GetMapping("/perfil")
    public String perfil() {
        return "perfil/perfil";
    }

    /* "Actualizar Información" */
    @PostMapping("/perfil/actualizar")
    public String actualizar(@RequestParam(value = "primerNombre", required = false) String primerNombre,
            @RequestParam(value = "segundoNombre", required = false) String segundoNombre,
            @RequestParam(value = "telefono", required = false) String telefono,
            Principal principal, RedirectAttributes redirectAttributes) {
        if (largo(primerNombre) > 30 || largo(segundoNombre) > 30 || largo(telefono) > 25) {
            redirectAttributes.addFlashAttribute("error", mensaje("perfil.error.datos"));
            return "redirect:/perfil";
        }
        usuarioService.actualizarPerfil(principal.getName(), primerNombre, segundoNombre, telefono);
        redirectAttributes.addFlashAttribute("modal", modal("fa-solid fa-check",
                mensaje("perfil.actualizado.titulo"), mensaje("perfil.actualizado.texto")));
        return "redirect:/perfil";
    }

    /* "Cambiar imagen" */
    @PostMapping("/perfil/imagen")
    public String imagen(@RequestParam("imagenFile") MultipartFile imagenFile, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarImagen(principal.getName(), imagenFile);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("perfil.imagen.ok"));
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
        }
        return "redirect:/perfil";
    }

    /* "Borrar cuenta" (después de confirmar en la ventana modal) */
    @PostMapping("/perfil/eliminar")
    public String eliminar(Principal principal, HttpServletRequest request, HttpServletResponse response,
            RedirectAttributes redirectAttributes) {
        usuarioService.darDeBaja(principal.getName());
        new SecurityContextLogoutHandler().logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        redirectAttributes.addFlashAttribute("todoOk", mensaje("perfil.baja.ok"));
        return "redirect:/";
    }

    private int largo(String valor) {
        return valor == null ? 0 : valor.trim().length();
    }

    static Map<String, String> modal(String icono, String titulo, String texto) {
        Map<String, String> modal = new LinkedHashMap<>();
        modal.put("icono", icono);
        modal.put("titulo", titulo);
        modal.put("texto", texto);
        return modal;
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

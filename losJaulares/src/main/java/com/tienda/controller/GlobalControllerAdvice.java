package com.tienda.controller;

import com.tienda.domain.Usuario;
import com.tienda.service.CarritoService;
import com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

/*
 * Atributos comunes para todas las vistas: usuario autenticado, si es administrador
 * y la cantidad de productos del carrito (contador del encabezado).
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final UsuarioService usuarioService;
    private final CarritoService carritoService;
    private final MessageSource messageSource;

    @ModelAttribute
    public void atributosGlobales(Model model, Principal principal, HttpServletRequest request) {
        Usuario usuario = null;
        if (principal != null) {
            usuario = usuarioService.getUsuarioPorUsername(principal.getName()).orElse(null);
        }
        model.addAttribute("usuarioActual", usuario);
        model.addAttribute("esAdmin", usuario != null && usuario.isAdmin());
        // La sesión se crea desde el inicio: guarda el carrito y el token CSRF de los formularios
        model.addAttribute("cantidadCarrito", carritoService.getCantidadTotal(request.getSession()));
    }

    /* Imagen más grande que spring.servlet.multipart.max-file-size */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoMuyGrande(HttpServletRequest request) {
        String texto = messageSource.getMessage("imagen.error.tamano", null, LocaleContextHolder.getLocale());
        RequestContextUtils.getOutputFlashMap(request).put("error", texto);
        return "redirect:" + rutaAnterior(request, "/");
    }

    /* Devuelve la ruta (del mismo sitio) desde la que se envió el formulario */
    public static String rutaAnterior(HttpServletRequest request, String porDefecto) {
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return porDefecto;
        }
        try {
            URI uri = URI.create(referer);
            if (uri.getHost() != null && !uri.getHost().equalsIgnoreCase(request.getServerName())) {
                return porDefecto;
            }
            String ruta = uri.getRawPath();
            if (ruta == null || !ruta.startsWith("/") || ruta.startsWith("//")) {
                return porDefecto;
            }
            return uri.getRawQuery() == null ? ruta : ruta + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return porDefecto;
        }
    }
}

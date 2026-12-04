package com.tienda.controller;

import com.tienda.domain.Usuario;
import com.tienda.service.NegocioException;
import com.tienda.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/* Mantenimiento (CRUD) de usuarios - rol ADMIN */
@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("roles", usuarioService.getRoles());
        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult,
            @RequestParam(value = "nuevaClave", required = false) String nuevaClave,
            @RequestParam(value = "idRoles", required = false) List<Integer> idRoles,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = mensaje("mensaje.actualizado");
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = mensaje("usuario.error04");
        } else {
            try {
                usuarioService.save(usuario, nuevaClave, idRoles, imagenFile);
            } catch (NegocioException e) {
                titulo = "error";
                mensaje = mensaje(e.getCodigo(), e.getArgumentos());
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = mensaje("usuario.error04");
            }
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje);
        return "redirect:/usuario/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("idUsuario") Integer idUsuario, Principal principal,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        var actual = usuarioService.getUsuarioPorUsername(principal.getName());
        if (actual.isPresent() && actual.get().getIdUsuario().equals(idUsuario)) {
            titulo = "error"; // Un administrador no puede eliminarse a sí mismo
            detalle = "usuario.error05";
        } else {
            try {
                usuarioService.delete(idUsuario);
            } catch (IllegalArgumentException e) {
                titulo = "error";
                detalle = "usuario.error01";
            } catch (IllegalStateException e) {
                titulo = "error";
                detalle = "usuario.error02";
            } catch (Exception e) {
                titulo = "error";
                detalle = "usuario.error03";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(detalle));
        return "redirect:/usuario/listado";
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

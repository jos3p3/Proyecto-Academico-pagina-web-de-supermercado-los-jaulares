package com.tienda.controller;

import com.tienda.domain.Usuario;
import com.tienda.service.NegocioException;
import com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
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

/*
 * Pantallas de acceso: "Registro", "Recuperar contraseña" y "Código de verificación".
 * Como el proyecto aún no envía correos, el código de verificación se muestra en
 * pantalla (modo demostración).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private static final String SESION_USUARIO = "recuperacion.usuario";
    private static final String SESION_CORREO = "recuperacion.correo";
    private static final String SESION_CODIGO = "recuperacion.codigo";
    private static final String SESION_EXPIRA = "recuperacion.expira";
    private static final String SESION_VERIFICADO = "recuperacion.verificado";
    private static final long VIGENCIA_MS = 10 * 60 * 1000L;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    /* ---------------- Registro ---------------- */
    @GetMapping("/nuevo")
    public String nuevo() {
        return "acceso/registro";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam("username") String username,
            @RequestParam(value = "telefono", required = false) String telefono,
            @RequestParam("correo") String correo,
            @RequestParam("password") String password,
            Model model, RedirectAttributes redirectAttributes) {
        String error = null;
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,30}")) {
            error = "registro.error.username";
        } else if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || correo.length() > 75) {
            error = "registro.error.correo";
        } else if (telefono != null && telefono.trim().length() > 25) {
            error = "registro.error.telefono";
        } else if (password == null || password.length() < 6) {
            error = "registro.error.password";
        }
        if (error == null) {
            try {
                usuarioService.registrar(username, telefono, correo, password);
                redirectAttributes.addFlashAttribute("modal", PerfilController.modal("fa-solid fa-check",
                        mensaje("registro.exito.titulo"), mensaje("registro.exito.texto")));
                return "redirect:/login";
            } catch (NegocioException e) {
                model.addAttribute("error", mensaje(e.getCodigo(), e.getArgumentos()));
            }
        } else {
            model.addAttribute("error", mensaje(error));
        }
        // Se conservan los datos digitados (excepto la contraseña)
        model.addAttribute("username", username);
        model.addAttribute("telefono", telefono);
        model.addAttribute("correo", correo);
        return "acceso/registro";
    }

    /* ---------------- Recuperar contraseña ---------------- */
    @GetMapping("/recordar")
    public String recordar() {
        return "acceso/recuperar";
    }

    @PostMapping("/recordar")
    public String enviarCodigo(@RequestParam("username") String username, @RequestParam("correo") String correo,
            HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuario = usuarioService.buscarParaRecuperar(username, correo);
        if (usuario.isEmpty()) {
            model.addAttribute("error", mensaje("recuperar.error.datos"));
            model.addAttribute("username", username);
            model.addAttribute("correo", correo);
            return "acceso/recuperar";
        }
        session.setAttribute(SESION_USUARIO, usuario.get().getUsername());
        session.setAttribute(SESION_CORREO, usuario.get().getCorreo());
        generarCodigo(session, redirectAttributes);
        return "redirect:/registro/verificar";
    }

    @PostMapping("/reenviar")
    public String reenviar(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute(SESION_USUARIO) == null) {
            return "redirect:/registro/recordar";
        }
        generarCodigo(session, redirectAttributes);
        return "redirect:/registro/verificar";
    }

    @GetMapping("/verificar")
    public String verificar(HttpSession session, Model model) {
        if (session.getAttribute(SESION_USUARIO) == null) {
            return "redirect:/registro/recordar";
        }
        model.addAttribute("correoOculto", ocultarCorreo((String) session.getAttribute(SESION_CORREO)));
        return "acceso/verificar";
    }

    @PostMapping("/verificar")
    public String validarCodigo(@RequestParam(value = "digito", required = false) List<String> digitos,
            HttpSession session, RedirectAttributes redirectAttributes) {
        String codigoSesion = (String) session.getAttribute(SESION_CODIGO);
        Long expira = (Long) session.getAttribute(SESION_EXPIRA);
        if (codigoSesion == null || expira == null) {
            return "redirect:/registro/recordar";
        }
        String codigo = digitos == null ? "" : String.join("", digitos).replaceAll("\\s", "");
        if (System.currentTimeMillis() > expira) {
            redirectAttributes.addFlashAttribute("error", mensaje("verificar.error.expirado"));
            return "redirect:/registro/verificar";
        }
        if (!codigoSesion.equals(codigo)) {
            redirectAttributes.addFlashAttribute("error", mensaje("verificar.error.codigo"));
            return "redirect:/registro/verificar";
        }
        session.setAttribute(SESION_VERIFICADO, Boolean.TRUE);
        redirectAttributes.addFlashAttribute("modal", PerfilController.modal("fa-solid fa-check",
                mensaje("verificar.exito.titulo"), mensaje("verificar.exito.texto")));
        return "redirect:/registro/nueva-clave";
    }

    @GetMapping("/nueva-clave")
    public String nuevaClave(HttpSession session) {
        if (!Boolean.TRUE.equals(session.getAttribute(SESION_VERIFICADO))) {
            return "redirect:/registro/recordar";
        }
        return "acceso/nueva-clave";
    }

    @PostMapping("/nueva-clave")
    public String guardarClave(@RequestParam("password") String password,
            @RequestParam("confirmacion") String confirmacion,
            HttpSession session, RedirectAttributes redirectAttributes) {
        String username = (String) session.getAttribute(SESION_USUARIO);
        if (username == null || !Boolean.TRUE.equals(session.getAttribute(SESION_VERIFICADO))) {
            return "redirect:/registro/recordar";
        }
        if (password == null || password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", mensaje("registro.error.password"));
            return "redirect:/registro/nueva-clave";
        }
        if (!password.equals(confirmacion)) {
            redirectAttributes.addFlashAttribute("error", mensaje("nuevaClave.error.coinciden"));
            return "redirect:/registro/nueva-clave";
        }
        usuarioService.cambiarClave(username, password);
        limpiarSesion(session);
        redirectAttributes.addFlashAttribute("todoOk", mensaje("nuevaClave.ok"));
        return "redirect:/login";
    }

    private void generarCodigo(HttpSession session, RedirectAttributes redirectAttributes) {
        String codigo = String.format("%05d", ALEATORIO.nextInt(100000));
        session.setAttribute(SESION_CODIGO, codigo);
        session.setAttribute(SESION_EXPIRA, System.currentTimeMillis() + VIGENCIA_MS);
        session.removeAttribute(SESION_VERIFICADO);
        // Modo demostración: se muestra el código porque todavía no se envían correos
        redirectAttributes.addFlashAttribute("codigoDemo", codigo);
    }

    private void limpiarSesion(HttpSession session) {
        session.removeAttribute(SESION_USUARIO);
        session.removeAttribute(SESION_CORREO);
        session.removeAttribute(SESION_CODIGO);
        session.removeAttribute(SESION_EXPIRA);
        session.removeAttribute(SESION_VERIFICADO);
    }

    private String ocultarCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            return "";
        }
        int arroba = correo.indexOf('@');
        String inicio = correo.substring(0, Math.min(2, arroba));
        return inicio + "***" + correo.substring(arroba);
    }

    private String mensaje(String llave, Object... argumentos) {
        return messageSource.getMessage(llave, argumentos, LocaleContextHolder.getLocale());
    }
}

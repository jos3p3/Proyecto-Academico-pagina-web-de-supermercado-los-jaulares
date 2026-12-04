package com.tienda.controller;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /* Pantalla "Inicio de sesión"; el POST /login lo procesa Spring Security */
    @GetMapping("/login")
    public String login(Principal principal) {
        if (principal != null) {
            return "redirect:/";
        }
        return "acceso/login";
    }

    @GetMapping("/errores/403")
    public String accesoDenegado() {
        return "errores/403";
    }
}

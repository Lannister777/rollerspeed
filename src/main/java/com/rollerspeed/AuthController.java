package com.rollerspeed;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    // Página de inicio de sesión personalizada
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}

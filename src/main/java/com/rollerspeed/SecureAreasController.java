package com.rollerspeed;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SecureAreasController {

    // Vistas protegidas por rol: requieren autenticación y rol específico.

    // Requiere rol ADMIN
    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }

    // Alias para admin
    @GetMapping({"/admins", "/panel", "/dashboard"})
    public String adminAliases() {
        return "admin";
    }

    // Requiere rol INSTRUCTOR
    @GetMapping("/instructor")
    public String instructor() {
        return "instructor";
    }

    // Alias en plural para instructores (evita 404 si se ingresa /instructores)
    @GetMapping("/instructores")
    public String instructores() {
        return "instructor";
    }

    // Requiere rol ALUMNO
    @GetMapping("/alumno")
    public String alumno() {
        return "alumno";
    }

    // Alias en plural para alumnos (evita 404 si se ingresa /alumnos)
    @GetMapping("/alumnos")
    public String alumnos() {
        return "alumno";
    }
}

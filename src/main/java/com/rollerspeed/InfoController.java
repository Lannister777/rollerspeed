package com.rollerspeed;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InfoController {

    // Controlador de páginas informativas públicas de la escuela.
    // Cada método atiende una ruta y retorna el nombre de la plantilla Thymeleaf correspondiente.

    // Página de inicio (home)
    @GetMapping("/")
    public String home() {
        return "home";
    }

    // Alias de inicio para evitar 404 si se accede a /home
    @GetMapping("/home")
    public String homeAlias() {
        return "home";
    }

    // Página: Misión
    @GetMapping("/mision")
    public String mision() {
        return "mision";
    }

    // Página: Visión
    @GetMapping("/vision")
    public String vision() {
        return "vision";
    }

    // Página: Valores
    @GetMapping("/valores")
    public String valores() {
        return "valores";
    }

    // Página: Servicios
    @GetMapping("/servicios")
    public String servicios() {
        return "servicios";
    }

    // Página: Eventos
    @GetMapping("/eventos")
    public String eventos() {
        return "eventos";
    }

    // Página: Corporativo
    @GetMapping("/corporativo")
    public String corporativo() {
        return "corporativo";
    }
}

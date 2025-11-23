package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Inscripcion;
import com.rollerspeed.repository.InscripcionRepository;

@Controller
@RequestMapping("/admin/inscripciones")
public class AdminInscripcionesController {

    private final InscripcionRepository inscripcionRepository;

    public AdminInscripcionesController(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Inscripcion> inscripciones = inscripcionRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaInscripcion"));
        model.addAttribute("inscripciones", inscripciones);
        return "admin-inscripciones";
    }
}

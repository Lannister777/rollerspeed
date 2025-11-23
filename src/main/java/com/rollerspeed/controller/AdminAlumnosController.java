package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Alumno;
import com.rollerspeed.repository.AlumnoRepository;

@Controller
@RequestMapping("/admin/alumnos")
public class AdminAlumnosController {

    private final AlumnoRepository alumnoRepository;

    public AdminAlumnosController(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Alumno> alumnos = alumnoRepository.findAll(Sort.by(Sort.Direction.ASC, "apellidos").and(Sort.by("nombres")));
        model.addAttribute("alumnos", alumnos);
        return "admin-alumnos";
    }
}

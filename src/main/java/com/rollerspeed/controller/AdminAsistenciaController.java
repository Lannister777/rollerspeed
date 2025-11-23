package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Asistencia;
import com.rollerspeed.repository.AsistenciaRepository;

@Controller
@RequestMapping("/admin/asistencia")
public class AdminAsistenciaController {

    private final AsistenciaRepository asistenciaRepository;

    public AdminAsistenciaController(AsistenciaRepository asistenciaRepository) {
        this.asistenciaRepository = asistenciaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Asistencia> registros = asistenciaRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
        model.addAttribute("asistencias", registros);
        return "admin-asistencia";
    }
}

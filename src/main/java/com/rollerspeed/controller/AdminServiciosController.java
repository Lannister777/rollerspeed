package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Servicio;
import com.rollerspeed.repository.ServicioRepository;

@Controller
@RequestMapping("/admin/servicios")
public class AdminServiciosController {

    private final ServicioRepository servicioRepository;

    public AdminServiciosController(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Servicio> servicios = servicioRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        model.addAttribute("servicios", servicios);
        return "admin-servicios";
    }
}

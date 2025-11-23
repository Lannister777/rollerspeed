package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Clase;
import com.rollerspeed.repository.ClaseRepository;

@Controller
@RequestMapping("/admin/clases")
public class AdminClasesController {

    private final ClaseRepository claseRepository;

    public AdminClasesController(ClaseRepository claseRepository) {
        this.claseRepository = claseRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Clase> clases = claseRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        model.addAttribute("clases", clases);
        return "admin-clases";
    }
}

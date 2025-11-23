package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Evento;
import com.rollerspeed.repository.EventoRepository;

@Controller
@RequestMapping("/admin/eventos")
public class AdminEventosController {

    private final EventoRepository eventoRepository;

    public AdminEventosController(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Evento> eventos = eventoRepository.findAll(Sort.by(Sort.Direction.ASC, "fecha"));
        model.addAttribute("eventos", eventos);
        return "admin-eventos";
    }
}

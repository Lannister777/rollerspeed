package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Pago;
import com.rollerspeed.repository.PagoRepository;

@Controller
@RequestMapping("/admin/pagos")
public class AdminPagosController {

    private final PagoRepository pagoRepository;

    public AdminPagosController(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    // Listado de pagos (solo ADMIN, protegido por SecurityConfig)
    @GetMapping
    public String listar(Model model) {
        List<Pago> pagos = pagoRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaPago"));
        model.addAttribute("pagos", pagos);
        return "admin-pagos";
    }
}

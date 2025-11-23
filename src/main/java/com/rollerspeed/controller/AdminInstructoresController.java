package com.rollerspeed.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Instructor;
import com.rollerspeed.repository.InstructorRepository;

@Controller
@RequestMapping("/admin/instructores")
public class AdminInstructoresController {

    private final InstructorRepository instructorRepository;

    public AdminInstructoresController(InstructorRepository instructorRepository) {
        this.instructorRepository = instructorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Instructor> instructores = instructorRepository.findAll(Sort.by(Sort.Direction.ASC, "apellidos").and(Sort.by("nombres")));
        model.addAttribute("instructores", instructores);
        return "admin-instructores";
    }
}

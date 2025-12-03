package com.rollerspeed.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.rollerspeed.model.Alumno;
import com.rollerspeed.model.Clase;
import com.rollerspeed.model.Inscripcion;
import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.ClaseRepository;
import com.rollerspeed.repository.InscripcionRepository;

@Controller
@RequestMapping("/clases")
public class ClasesController {

    private static final Logger logger = LoggerFactory.getLogger(ClasesController.class);
    
    private final ClaseRepository claseRepository;
    private final AlumnoRepository alumnoRepository;
    private final InscripcionRepository inscripcionRepository;

    public ClasesController(
            ClaseRepository claseRepository,
            AlumnoRepository alumnoRepository,
            InscripcionRepository inscripcionRepository) {
        this.claseRepository = claseRepository;
        this.alumnoRepository = alumnoRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Muestra la página de estudiantes en clases
     */
    @GetMapping("/estudiantes")
    public String estudiantes(Model model) {
        try {
            List<Clase> clases = claseRepository.findAll(Sort.by("nombre"));
            logger.info("Total de clases encontradas (estudiantes): {}", clases.size());
            model.addAttribute("clases", clases);
        } catch (Exception e) {
            logger.error("Error al obtener clases: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "clases-estudiantes";
    }

    /**
     * Lista todos los estudiantes con sus clases
     */
    @GetMapping("/listar")
    public String listarEstudiantes(Model model) {
        try {
            List<Alumno> alumnos = alumnoRepository.findAll(Sort.by(Sort.Direction.ASC, "apellidos").and(Sort.by("nombres")));
            List<Inscripcion> inscripciones = inscripcionRepository.findAll();
            List<Clase> clases = claseRepository.findAll();

            logger.info("Total alumnos: {}, Inscripciones: {}, Clases: {}", 
                alumnos.size(), inscripciones.size(), clases.size());

            model.addAttribute("alumnos", alumnos);
            model.addAttribute("inscripciones", inscripciones);
            model.addAttribute("clases", clases);
        } catch (Exception e) {
            logger.error("Error al obtener datos: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "clases-listar";
    }

    /**
     * Muestra el calendario/horario de clases
     */
    @GetMapping("/calendario")
    public String calendario(Model model) {
        try {
            List<Clase> clases = claseRepository.findAll(Sort.by("horario"));
            logger.info("Total de clases encontradas (calendario): {}", clases.size());
            model.addAttribute("clases", clases);
        } catch (Exception e) {
            logger.error("Error al obtener clases: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "clases-calendario";
    }
}


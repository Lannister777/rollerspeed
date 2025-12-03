package com.rollerspeed.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rollerspeed.model.Alumno;
import com.rollerspeed.model.Instructor;
import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.InstructorRepository;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final AlumnoRepository alumnoRepository;
    private final InstructorRepository instructorRepository;

    public RegistroController(AlumnoRepository alumnoRepository, InstructorRepository instructorRepository) {
        this.alumnoRepository = alumnoRepository;
        this.instructorRepository = instructorRepository;
    }

    /**
     * Muestra el formulario de inscripción de estudiantes
     */
    @GetMapping("/estudiante")
    public String mostrarFormularioEstudiante(Model model) {
        model.addAttribute("alumno", new Alumno());
        return "registro-estudiante";
    }

    /**
     * Procesa el registro de un nuevo estudiante
     */
    @PostMapping("/estudiante")
    public String registrarEstudiante(@ModelAttribute Alumno alumno, RedirectAttributes redirectAttributes) {
        try {
            // Validar que el email no esté duplicado
            if (alumnoRepository.findByEmail(alumno.getEmail()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "El email ya está registrado. Por favor, use otro email.");
                return "redirect:/registro/estudiante";
            }

            // Establecer fecha de registro
            alumno.setFechaRegistro(LocalDateTime.now());

            // Guardar el estudiante
            alumnoRepository.save(alumno);

            redirectAttributes.addFlashAttribute("success", 
                "¡Registro exitoso! Tu información ha sido guardada. Un administrador se pondrá en contacto contigo.");
            return "redirect:/registro/estudiante";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al registrar. Por favor, verifica los datos e intenta nuevamente.");
            return "redirect:/registro/estudiante";
        }
    }

    /**
     * Muestra el formulario de inscripción de instructores
     */
    @GetMapping("/instructor")
    public String mostrarFormularioInstructor(Model model) {
        model.addAttribute("instructor", new Instructor());
        return "registro-instructor";
    }

    /**
     * Procesa el registro de un nuevo instructor
     */
    @PostMapping("/instructor")
    public String registrarInstructor(@ModelAttribute Instructor instructor, RedirectAttributes redirectAttributes) {
        try {
            // Validar que el email no esté duplicado
            if (instructorRepository.findByEmail(instructor.getEmail()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "El email ya está registrado. Por favor, use otro email.");
                return "redirect:/registro/instructor";
            }

            // Establecer fecha de contratación si no está establecida
            if (instructor.getFechaContratacion() == null) {
                instructor.setFechaContratacion(LocalDate.now());
            }

            // Guardar el instructor
            instructorRepository.save(instructor);

            redirectAttributes.addFlashAttribute("success", 
                "¡Registro exitoso! Tu información ha sido guardada. Un administrador revisará tu solicitud.");
            return "redirect:/registro/instructor";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al registrar. Por favor, verifica los datos e intenta nuevamente.");
            return "redirect:/registro/instructor";
        }
    }
}


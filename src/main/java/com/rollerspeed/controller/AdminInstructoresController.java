package com.rollerspeed.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rollerspeed.model.Instructor;
import com.rollerspeed.repository.InstructorRepository;

@Controller
@RequestMapping("/admin/instructores")
public class AdminInstructoresController {

    private static final Logger logger = LoggerFactory.getLogger(AdminInstructoresController.class);
    private final InstructorRepository instructorRepository;

    public AdminInstructoresController(InstructorRepository instructorRepository) {
        this.instructorRepository = instructorRepository;
    }

    // READ - Listar todos los instructores
    @GetMapping
    public String listar(Model model) {
        try {
            List<Instructor> instructores = instructorRepository.findAll(Sort.by(Sort.Direction.ASC, "apellidos").and(Sort.by("nombres")));
            logger.info("Total de instructores encontrados: {}", instructores.size());
            model.addAttribute("instructores", instructores);
        } catch (Exception e) {
            logger.error("Error al obtener instructores: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-instructores";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("instructor", new Instructor());
        model.addAttribute("modo", "crear");
        return "admin-instructor-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Instructor instructor, RedirectAttributes redirectAttributes) {
        try {
            // Validar email único
            if (instructor.getEmail() != null && !instructor.getEmail().isEmpty()) {
                Optional<Instructor> existente = instructorRepository.findByEmail(instructor.getEmail());
                if (existente.isPresent()) {
                    redirectAttributes.addFlashAttribute("error", "El email ya está registrado.");
                    return "redirect:/admin/instructores/nuevo";
                }
            }

            if (instructor.getFechaContratacion() == null) {
                instructor.setFechaContratacion(LocalDate.now());
            }

            instructorRepository.save(instructor);
            logger.info("Instructor creado: {}", instructor.getId());
            redirectAttributes.addFlashAttribute("success", "Instructor creado exitosamente.");
            return "redirect:/admin/instructores";
        } catch (Exception e) {
            logger.error("Error al crear instructor: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el instructor: " + e.getMessage());
            return "redirect:/admin/instructores/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Instructor> instructor = instructorRepository.findById(id);
            if (instructor.isPresent()) {
                model.addAttribute("instructor", instructor.get());
                model.addAttribute("modo", "editar");
                return "admin-instructor-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Instructor no encontrado.");
                return "redirect:/admin/instructores";
            }
        } catch (Exception e) {
            logger.error("Error al cargar instructor para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el instructor.");
            return "redirect:/admin/instructores";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Instructor instructor, RedirectAttributes redirectAttributes) {
        try {
            Optional<Instructor> existente = instructorRepository.findById(id);
            if (existente.isPresent()) {
                Instructor instructorActualizado = existente.get();
                
                // Validar email único
                if (instructor.getEmail() != null && !instructor.getEmail().isEmpty()) {
                    Optional<Instructor> emailExistente = instructorRepository.findByEmail(instructor.getEmail());
                    if (emailExistente.isPresent() && !emailExistente.get().getId().equals(id)) {
                        redirectAttributes.addFlashAttribute("error", "El email ya está registrado.");
                        return "redirect:/admin/instructores/" + id + "/editar";
                    }
                }

                // Actualizar campos
                instructorActualizado.setNombres(instructor.getNombres());
                instructorActualizado.setApellidos(instructor.getApellidos());
                instructorActualizado.setEmail(instructor.getEmail());
                instructorActualizado.setTelefono(instructor.getTelefono());
                instructorActualizado.setFechaContratacion(instructor.getFechaContratacion());

                instructorRepository.save(instructorActualizado);
                logger.info("Instructor actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Instructor actualizado exitosamente.");
                return "redirect:/admin/instructores";
            } else {
                redirectAttributes.addFlashAttribute("error", "Instructor no encontrado.");
                return "redirect:/admin/instructores";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar instructor: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el instructor: " + e.getMessage());
            return "redirect:/admin/instructores/" + id + "/editar";
        }
    }

    // DELETE - Eliminar instructor
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Instructor> instructor = instructorRepository.findById(id);
            if (instructor.isPresent()) {
                instructorRepository.deleteById(id);
                logger.info("Instructor eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Instructor eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Instructor no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar instructor: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el instructor. Puede tener clases asignadas.");
        }
        return "redirect:/admin/instructores";
    }
}

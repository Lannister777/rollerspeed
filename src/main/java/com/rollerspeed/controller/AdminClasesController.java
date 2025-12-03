package com.rollerspeed.controller;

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

import com.rollerspeed.model.Clase;
import com.rollerspeed.model.Instructor;
import com.rollerspeed.repository.ClaseRepository;
import com.rollerspeed.repository.InstructorRepository;

@Controller
@RequestMapping("/admin/clases")
public class AdminClasesController {

    private static final Logger logger = LoggerFactory.getLogger(AdminClasesController.class);
    private final ClaseRepository claseRepository;
    private final InstructorRepository instructorRepository;

    public AdminClasesController(ClaseRepository claseRepository, InstructorRepository instructorRepository) {
        this.claseRepository = claseRepository;
        this.instructorRepository = instructorRepository;
    }

    // READ - Listar todas las clases
    @GetMapping
    public String listar(Model model) {
        try {
            List<Clase> clases = claseRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
            logger.info("Total de clases encontradas: {}", clases.size());
            model.addAttribute("clases", clases);
        } catch (Exception e) {
            logger.error("Error al obtener clases: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-clases";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("clase", new Clase());
        model.addAttribute("modo", "crear");
        List<Instructor> instructores = instructorRepository.findAll(Sort.by("apellidos"));
        model.addAttribute("instructores", instructores);
        return "admin-clase-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Clase clase, RedirectAttributes redirectAttributes) {
        try {
            if (clase.getCupo() == null || clase.getCupo() <= 0) {
                clase.setCupo(20); // Valor por defecto
            }
            claseRepository.save(clase);
            logger.info("Clase creada: {}", clase.getId());
            redirectAttributes.addFlashAttribute("success", "Clase creada exitosamente.");
            return "redirect:/admin/clases";
        } catch (Exception e) {
            logger.error("Error al crear clase: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear la clase: " + e.getMessage());
            return "redirect:/admin/clases/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Clase> clase = claseRepository.findById(id);
            if (clase.isPresent()) {
                model.addAttribute("clase", clase.get());
                model.addAttribute("modo", "editar");
                List<Instructor> instructores = instructorRepository.findAll(Sort.by("apellidos"));
                model.addAttribute("instructores", instructores);
                return "admin-clase-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Clase no encontrada.");
                return "redirect:/admin/clases";
            }
        } catch (Exception e) {
            logger.error("Error al cargar clase para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar la clase.");
            return "redirect:/admin/clases";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Clase clase, RedirectAttributes redirectAttributes) {
        try {
            Optional<Clase> existente = claseRepository.findById(id);
            if (existente.isPresent()) {
                Clase claseActualizada = existente.get();
                
                // Actualizar campos
                claseActualizada.setNombre(clase.getNombre());
                claseActualizada.setNivel(clase.getNivel());
                claseActualizada.setHorario(clase.getHorario());
                claseActualizada.setCupo(clase.getCupo());
                claseActualizada.setInstructorId(clase.getInstructorId());

                claseRepository.save(claseActualizada);
                logger.info("Clase actualizada: {}", id);
                redirectAttributes.addFlashAttribute("success", "Clase actualizada exitosamente.");
                return "redirect:/admin/clases";
            } else {
                redirectAttributes.addFlashAttribute("error", "Clase no encontrada.");
                return "redirect:/admin/clases";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar clase: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la clase: " + e.getMessage());
            return "redirect:/admin/clases/" + id + "/editar";
        }
    }

    // DELETE - Eliminar clase
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Clase> clase = claseRepository.findById(id);
            if (clase.isPresent()) {
                claseRepository.deleteById(id);
                logger.info("Clase eliminada: {}", id);
                redirectAttributes.addFlashAttribute("success", "Clase eliminada exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Clase no encontrada.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar clase: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la clase. Puede tener inscripciones asociadas.");
        }
        return "redirect:/admin/clases";
    }
}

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

import com.rollerspeed.model.Alumno;
import com.rollerspeed.model.Clase;
import com.rollerspeed.model.Inscripcion;
import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.ClaseRepository;
import com.rollerspeed.repository.InscripcionRepository;

@Controller
@RequestMapping("/admin/inscripciones")
public class AdminInscripcionesController {

    private static final Logger logger = LoggerFactory.getLogger(AdminInscripcionesController.class);
    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final ClaseRepository claseRepository;

    public AdminInscripcionesController(
            InscripcionRepository inscripcionRepository,
            AlumnoRepository alumnoRepository,
            ClaseRepository claseRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.alumnoRepository = alumnoRepository;
        this.claseRepository = claseRepository;
    }

    // READ - Listar todas las inscripciones
    @GetMapping
    public String listar(Model model) {
        try {
            List<Inscripcion> inscripciones = inscripcionRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaInscripcion"));
            logger.info("Total de inscripciones encontradas: {}", inscripciones.size());
            model.addAttribute("inscripciones", inscripciones);
        } catch (Exception e) {
            logger.error("Error al obtener inscripciones: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-inscripciones";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("inscripcion", new Inscripcion());
        model.addAttribute("modo", "crear");
        List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
        List<Clase> clases = claseRepository.findAll(Sort.by("nombre"));
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("clases", clases);
        return "admin-inscripcion-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Inscripcion inscripcion, RedirectAttributes redirectAttributes) {
        try {
            if (inscripcion.getFechaInscripcion() == null) {
                inscripcion.setFechaInscripcion(LocalDate.now());
            }
            if (inscripcion.getEstado() == null || inscripcion.getEstado().isEmpty()) {
                inscripcion.setEstado("ACTIVA");
            }
            inscripcionRepository.save(inscripcion);
            logger.info("Inscripción creada: {}", inscripcion.getId());
            redirectAttributes.addFlashAttribute("success", "Inscripción creada exitosamente.");
            return "redirect:/admin/inscripciones";
        } catch (Exception e) {
            logger.error("Error al crear inscripción: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear la inscripción: " + e.getMessage());
            return "redirect:/admin/inscripciones/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Inscripcion> inscripcion = inscripcionRepository.findById(id);
            if (inscripcion.isPresent()) {
                model.addAttribute("inscripcion", inscripcion.get());
                model.addAttribute("modo", "editar");
                List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
                List<Clase> clases = claseRepository.findAll(Sort.by("nombre"));
                model.addAttribute("alumnos", alumnos);
                model.addAttribute("clases", clases);
                return "admin-inscripcion-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Inscripción no encontrada.");
                return "redirect:/admin/inscripciones";
            }
        } catch (Exception e) {
            logger.error("Error al cargar inscripción para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar la inscripción.");
            return "redirect:/admin/inscripciones";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Inscripcion inscripcion, RedirectAttributes redirectAttributes) {
        try {
            Optional<Inscripcion> existente = inscripcionRepository.findById(id);
            if (existente.isPresent()) {
                Inscripcion inscripcionActualizada = existente.get();
                inscripcionActualizada.setAlumnoId(inscripcion.getAlumnoId());
                inscripcionActualizada.setClaseId(inscripcion.getClaseId());
                inscripcionActualizada.setFechaInscripcion(inscripcion.getFechaInscripcion());
                inscripcionActualizada.setEstado(inscripcion.getEstado());
                inscripcionRepository.save(inscripcionActualizada);
                logger.info("Inscripción actualizada: {}", id);
                redirectAttributes.addFlashAttribute("success", "Inscripción actualizada exitosamente.");
                return "redirect:/admin/inscripciones";
            } else {
                redirectAttributes.addFlashAttribute("error", "Inscripción no encontrada.");
                return "redirect:/admin/inscripciones";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar inscripción: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la inscripción: " + e.getMessage());
            return "redirect:/admin/inscripciones/" + id + "/editar";
        }
    }

    // DELETE - Eliminar inscripción
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Inscripcion> inscripcion = inscripcionRepository.findById(id);
            if (inscripcion.isPresent()) {
                inscripcionRepository.deleteById(id);
                logger.info("Inscripción eliminada: {}", id);
                redirectAttributes.addFlashAttribute("success", "Inscripción eliminada exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Inscripción no encontrada.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar inscripción: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la inscripción.");
        }
        return "redirect:/admin/inscripciones";
    }
}

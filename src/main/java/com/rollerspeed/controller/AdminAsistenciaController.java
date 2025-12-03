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
import com.rollerspeed.model.Asistencia;
import com.rollerspeed.model.Clase;
import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.AsistenciaRepository;
import com.rollerspeed.repository.ClaseRepository;

@Controller
@RequestMapping("/admin/asistencia")
public class AdminAsistenciaController {

    private static final Logger logger = LoggerFactory.getLogger(AdminAsistenciaController.class);
    private final AsistenciaRepository asistenciaRepository;
    private final AlumnoRepository alumnoRepository;
    private final ClaseRepository claseRepository;

    public AdminAsistenciaController(
            AsistenciaRepository asistenciaRepository,
            AlumnoRepository alumnoRepository,
            ClaseRepository claseRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.alumnoRepository = alumnoRepository;
        this.claseRepository = claseRepository;
    }

    // READ - Listar todos los registros de asistencia
    @GetMapping
    public String listar(Model model) {
        try {
            List<Asistencia> registros = asistenciaRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
            logger.info("Total de registros de asistencia encontrados: {}", registros.size());
            model.addAttribute("asistencias", registros);
        } catch (Exception e) {
            logger.error("Error al obtener asistencias: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-asistencia";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("asistencia", new Asistencia());
        model.addAttribute("modo", "crear");
        List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
        List<Clase> clases = claseRepository.findAll(Sort.by("nombre"));
        model.addAttribute("alumnos", alumnos);
        model.addAttribute("clases", clases);
        return "admin-asistencia-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Asistencia asistencia, RedirectAttributes redirectAttributes) {
        try {
            if (asistencia.getFecha() == null) {
                asistencia.setFecha(LocalDate.now());
            }
            if (asistencia.getPresente() == null) {
                asistencia.setPresente(true);
            }
            asistenciaRepository.save(asistencia);
            logger.info("Registro de asistencia creado: {}", asistencia.getId());
            redirectAttributes.addFlashAttribute("success", "Registro de asistencia creado exitosamente.");
            return "redirect:/admin/asistencia";
        } catch (Exception e) {
            logger.error("Error al crear registro de asistencia: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el registro: " + e.getMessage());
            return "redirect:/admin/asistencia/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Asistencia> asistencia = asistenciaRepository.findById(id);
            if (asistencia.isPresent()) {
                model.addAttribute("asistencia", asistencia.get());
                model.addAttribute("modo", "editar");
                List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
                List<Clase> clases = claseRepository.findAll(Sort.by("nombre"));
                model.addAttribute("alumnos", alumnos);
                model.addAttribute("clases", clases);
                return "admin-asistencia-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Registro de asistencia no encontrado.");
                return "redirect:/admin/asistencia";
            }
        } catch (Exception e) {
            logger.error("Error al cargar registro de asistencia para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el registro.");
            return "redirect:/admin/asistencia";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Asistencia asistencia, RedirectAttributes redirectAttributes) {
        try {
            Optional<Asistencia> existente = asistenciaRepository.findById(id);
            if (existente.isPresent()) {
                Asistencia asistenciaActualizada = existente.get();
                asistenciaActualizada.setClaseId(asistencia.getClaseId());
                asistenciaActualizada.setAlumnoId(asistencia.getAlumnoId());
                asistenciaActualizada.setFecha(asistencia.getFecha());
                asistenciaActualizada.setPresente(asistencia.getPresente());
                asistenciaRepository.save(asistenciaActualizada);
                logger.info("Registro de asistencia actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Registro de asistencia actualizado exitosamente.");
                return "redirect:/admin/asistencia";
            } else {
                redirectAttributes.addFlashAttribute("error", "Registro de asistencia no encontrado.");
                return "redirect:/admin/asistencia";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar registro de asistencia: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el registro: " + e.getMessage());
            return "redirect:/admin/asistencia/" + id + "/editar";
        }
    }

    // DELETE - Eliminar registro de asistencia
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Asistencia> asistencia = asistenciaRepository.findById(id);
            if (asistencia.isPresent()) {
                asistenciaRepository.deleteById(id);
                logger.info("Registro de asistencia eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Registro de asistencia eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Registro de asistencia no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar registro de asistencia: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el registro.");
        }
        return "redirect:/admin/asistencia";
    }
}

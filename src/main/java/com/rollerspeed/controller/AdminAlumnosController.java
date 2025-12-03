package com.rollerspeed.controller;

import java.time.LocalDateTime;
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
import com.rollerspeed.repository.AlumnoRepository;

@Controller
@RequestMapping("/admin/alumnos")
public class AdminAlumnosController {

    private static final Logger logger = LoggerFactory.getLogger(AdminAlumnosController.class);
    private final AlumnoRepository alumnoRepository;

    public AdminAlumnosController(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    // READ - Listar todos los alumnos
    @GetMapping
    public String listar(Model model) {
        try {
            List<Alumno> alumnos = alumnoRepository.findAll(Sort.by(Sort.Direction.ASC, "apellidos").and(Sort.by("nombres")));
            logger.info("Total de alumnos encontrados: {}", alumnos.size());
            model.addAttribute("alumnos", alumnos);
        } catch (Exception e) {
            logger.error("Error al obtener alumnos: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-alumnos";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("alumno", new Alumno());
        model.addAttribute("modo", "crear");
        return "admin-alumno-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Alumno alumno, RedirectAttributes redirectAttributes) {
        try {
            // Validar email único
            if (alumno.getEmail() != null && !alumno.getEmail().isEmpty()) {
                Optional<Alumno> existente = alumnoRepository.findByEmail(alumno.getEmail());
                if (existente.isPresent() && !existente.get().getId().equals(alumno.getId())) {
                    redirectAttributes.addFlashAttribute("error", "El email ya está registrado.");
                    return "redirect:/admin/alumnos/nuevo";
                }
            }

            if (alumno.getFechaRegistro() == null) {
                alumno.setFechaRegistro(LocalDateTime.now());
            }

            alumnoRepository.save(alumno);
            logger.info("Alumno creado: {}", alumno.getId());
            redirectAttributes.addFlashAttribute("success", "Alumno creado exitosamente.");
            return "redirect:/admin/alumnos";
        } catch (Exception e) {
            logger.error("Error al crear alumno: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el alumno: " + e.getMessage());
            return "redirect:/admin/alumnos/nuevo";
        }
    }

    // READ - Ver detalles de un alumno
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Alumno> alumno = alumnoRepository.findById(id);
            if (alumno.isPresent()) {
                model.addAttribute("alumno", alumno.get());
                return "admin-alumno-detalle";
            } else {
                redirectAttributes.addFlashAttribute("error", "Alumno no encontrado.");
                return "redirect:/admin/alumnos";
            }
        } catch (Exception e) {
            logger.error("Error al obtener alumno: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el alumno.");
            return "redirect:/admin/alumnos";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Alumno> alumno = alumnoRepository.findById(id);
            if (alumno.isPresent()) {
                model.addAttribute("alumno", alumno.get());
                model.addAttribute("modo", "editar");
                return "admin-alumno-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Alumno no encontrado.");
                return "redirect:/admin/alumnos";
            }
        } catch (Exception e) {
            logger.error("Error al cargar alumno para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el alumno.");
            return "redirect:/admin/alumnos";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Alumno alumno, RedirectAttributes redirectAttributes) {
        try {
            Optional<Alumno> existente = alumnoRepository.findById(id);
            if (existente.isPresent()) {
                Alumno alumnoActualizado = existente.get();
                
                // Validar email único
                if (alumno.getEmail() != null && !alumno.getEmail().isEmpty()) {
                    Optional<Alumno> emailExistente = alumnoRepository.findByEmail(alumno.getEmail());
                    if (emailExistente.isPresent() && !emailExistente.get().getId().equals(id)) {
                        redirectAttributes.addFlashAttribute("error", "El email ya está registrado.");
                        return "redirect:/admin/alumnos/" + id + "/editar";
                    }
                }

                // Actualizar campos
                alumnoActualizado.setNombres(alumno.getNombres());
                alumnoActualizado.setApellidos(alumno.getApellidos());
                alumnoActualizado.setFechaNacimiento(alumno.getFechaNacimiento());
                alumnoActualizado.setGenero(alumno.getGenero());
                alumnoActualizado.setEmail(alumno.getEmail());
                alumnoActualizado.setTelefono(alumno.getTelefono());
                // No actualizar fechaRegistro

                alumnoRepository.save(alumnoActualizado);
                logger.info("Alumno actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Alumno actualizado exitosamente.");
                return "redirect:/admin/alumnos";
            } else {
                redirectAttributes.addFlashAttribute("error", "Alumno no encontrado.");
                return "redirect:/admin/alumnos";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar alumno: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el alumno: " + e.getMessage());
            return "redirect:/admin/alumnos/" + id + "/editar";
        }
    }

    // DELETE - Eliminar alumno
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Alumno> alumno = alumnoRepository.findById(id);
            if (alumno.isPresent()) {
                alumnoRepository.deleteById(id);
                logger.info("Alumno eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Alumno eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Alumno no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar alumno: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el alumno. Puede tener registros relacionados.");
        }
        return "redirect:/admin/alumnos";
    }
}

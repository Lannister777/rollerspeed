package com.rollerspeed.controller;

import java.math.BigDecimal;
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

import com.rollerspeed.model.Servicio;
import com.rollerspeed.repository.ServicioRepository;

@Controller
@RequestMapping("/admin/servicios")
public class AdminServiciosController {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiciosController.class);
    private final ServicioRepository servicioRepository;

    public AdminServiciosController(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    // READ - Listar todos los servicios
    @GetMapping
    public String listar(Model model) {
        try {
            List<Servicio> servicios = servicioRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
            logger.info("Total de servicios encontrados: {}", servicios.size());
            model.addAttribute("servicios", servicios);
        } catch (Exception e) {
            logger.error("Error al obtener servicios: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-servicios";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("modo", "crear");
        return "admin-servicio-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Servicio servicio, RedirectAttributes redirectAttributes) {
        try {
            if (servicio.getPrecio() == null) {
                servicio.setPrecio(BigDecimal.ZERO);
            }
            servicioRepository.save(servicio);
            logger.info("Servicio creado: {}", servicio.getId());
            redirectAttributes.addFlashAttribute("success", "Servicio creado exitosamente.");
            return "redirect:/admin/servicios";
        } catch (Exception e) {
            logger.error("Error al crear servicio: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el servicio: " + e.getMessage());
            return "redirect:/admin/servicios/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Servicio> servicio = servicioRepository.findById(id);
            if (servicio.isPresent()) {
                model.addAttribute("servicio", servicio.get());
                model.addAttribute("modo", "editar");
                return "admin-servicio-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Servicio no encontrado.");
                return "redirect:/admin/servicios";
            }
        } catch (Exception e) {
            logger.error("Error al cargar servicio para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el servicio.");
            return "redirect:/admin/servicios";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Servicio servicio, RedirectAttributes redirectAttributes) {
        try {
            Optional<Servicio> existente = servicioRepository.findById(id);
            if (existente.isPresent()) {
                Servicio servicioActualizado = existente.get();
                servicioActualizado.setNombre(servicio.getNombre());
                servicioActualizado.setDescripcion(servicio.getDescripcion());
                servicioActualizado.setPrecio(servicio.getPrecio());
                servicioRepository.save(servicioActualizado);
                logger.info("Servicio actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Servicio actualizado exitosamente.");
                return "redirect:/admin/servicios";
            } else {
                redirectAttributes.addFlashAttribute("error", "Servicio no encontrado.");
                return "redirect:/admin/servicios";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar servicio: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el servicio: " + e.getMessage());
            return "redirect:/admin/servicios/" + id + "/editar";
        }
    }

    // DELETE - Eliminar servicio
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Servicio> servicio = servicioRepository.findById(id);
            if (servicio.isPresent()) {
                servicioRepository.deleteById(id);
                logger.info("Servicio eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Servicio eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Servicio no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar servicio: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el servicio.");
        }
        return "redirect:/admin/servicios";
    }
}

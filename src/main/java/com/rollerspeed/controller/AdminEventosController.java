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

import com.rollerspeed.model.Evento;
import com.rollerspeed.repository.EventoRepository;

@Controller
@RequestMapping("/admin/eventos")
public class AdminEventosController {

    private static final Logger logger = LoggerFactory.getLogger(AdminEventosController.class);
    private final EventoRepository eventoRepository;

    public AdminEventosController(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    // READ - Listar todos los eventos
    @GetMapping
    public String listar(Model model) {
        try {
            List<Evento> eventos = eventoRepository.findAll(Sort.by(Sort.Direction.ASC, "fecha"));
            logger.info("Total de eventos encontrados: {}", eventos.size());
            model.addAttribute("eventos", eventos);
        } catch (Exception e) {
            logger.error("Error al obtener eventos: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-eventos";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("evento", new Evento());
        model.addAttribute("modo", "crear");
        return "admin-evento-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Evento evento, RedirectAttributes redirectAttributes) {
        try {
            eventoRepository.save(evento);
            logger.info("Evento creado: {}", evento.getId());
            redirectAttributes.addFlashAttribute("success", "Evento creado exitosamente.");
            return "redirect:/admin/eventos";
        } catch (Exception e) {
            logger.error("Error al crear evento: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el evento: " + e.getMessage());
            return "redirect:/admin/eventos/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Evento> evento = eventoRepository.findById(id);
            if (evento.isPresent()) {
                model.addAttribute("evento", evento.get());
                model.addAttribute("modo", "editar");
                return "admin-evento-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Evento no encontrado.");
                return "redirect:/admin/eventos";
            }
        } catch (Exception e) {
            logger.error("Error al cargar evento para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el evento.");
            return "redirect:/admin/eventos";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Evento evento, RedirectAttributes redirectAttributes) {
        try {
            Optional<Evento> existente = eventoRepository.findById(id);
            if (existente.isPresent()) {
                Evento eventoActualizado = existente.get();
                eventoActualizado.setTitulo(evento.getTitulo());
                eventoActualizado.setFecha(evento.getFecha());
                eventoActualizado.setLugar(evento.getLugar());
                eventoActualizado.setDescripcion(evento.getDescripcion());
                eventoRepository.save(eventoActualizado);
                logger.info("Evento actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Evento actualizado exitosamente.");
                return "redirect:/admin/eventos";
            } else {
                redirectAttributes.addFlashAttribute("error", "Evento no encontrado.");
                return "redirect:/admin/eventos";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar evento: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el evento: " + e.getMessage());
            return "redirect:/admin/eventos/" + id + "/editar";
        }
    }

    // DELETE - Eliminar evento
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Evento> evento = eventoRepository.findById(id);
            if (evento.isPresent()) {
                eventoRepository.deleteById(id);
                logger.info("Evento eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Evento eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Evento no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar evento: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el evento.");
        }
        return "redirect:/admin/eventos";
    }
}

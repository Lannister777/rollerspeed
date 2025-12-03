package com.rollerspeed.controller;

import java.math.BigDecimal;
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
import com.rollerspeed.model.Pago;
import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.PagoRepository;

@Controller
@RequestMapping("/admin/pagos")
public class AdminPagosController {

    private static final Logger logger = LoggerFactory.getLogger(AdminPagosController.class);
    private final PagoRepository pagoRepository;
    private final AlumnoRepository alumnoRepository;

    public AdminPagosController(PagoRepository pagoRepository, AlumnoRepository alumnoRepository) {
        this.pagoRepository = pagoRepository;
        this.alumnoRepository = alumnoRepository;
    }

    // READ - Listar todos los pagos
    @GetMapping
    public String listar(Model model) {
        try {
            List<Pago> pagos = pagoRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaPago"));
            logger.info("Total de pagos encontrados: {}", pagos.size());
            model.addAttribute("pagos", pagos);
        } catch (Exception e) {
            logger.error("Error al obtener pagos: ", e);
            model.addAttribute("error", "Error al cargar los datos: " + e.getMessage());
        }
        return "admin-pagos";
    }

    // CREATE - Mostrar formulario de creación
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("pago", new Pago());
        model.addAttribute("modo", "crear");
        List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
        model.addAttribute("alumnos", alumnos);
        return "admin-pago-form";
    }

    // CREATE - Procesar creación
    @PostMapping("/nuevo")
    public String crear(@ModelAttribute Pago pago, RedirectAttributes redirectAttributes) {
        try {
            if (pago.getFechaPago() == null) {
                pago.setFechaPago(LocalDateTime.now());
            }
            if (pago.getEstado() == null || pago.getEstado().isEmpty()) {
                pago.setEstado("PENDIENTE");
            }
            if (pago.getMonto() == null) {
                pago.setMonto(BigDecimal.ZERO);
            }
            pagoRepository.save(pago);
            logger.info("Pago creado: {}", pago.getId());
            redirectAttributes.addFlashAttribute("success", "Pago creado exitosamente.");
            return "redirect:/admin/pagos";
        } catch (Exception e) {
            logger.error("Error al crear pago: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al crear el pago: " + e.getMessage());
            return "redirect:/admin/pagos/nuevo";
        }
    }

    // UPDATE - Mostrar formulario de edición
    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Pago> pago = pagoRepository.findById(id);
            if (pago.isPresent()) {
                model.addAttribute("pago", pago.get());
                model.addAttribute("modo", "editar");
                List<Alumno> alumnos = alumnoRepository.findAll(Sort.by("apellidos"));
                model.addAttribute("alumnos", alumnos);
                return "admin-pago-form";
            } else {
                redirectAttributes.addFlashAttribute("error", "Pago no encontrado.");
                return "redirect:/admin/pagos";
            }
        } catch (Exception e) {
            logger.error("Error al cargar pago para editar: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al cargar el pago.");
            return "redirect:/admin/pagos";
        }
    }

    // UPDATE - Procesar actualización
    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Pago pago, RedirectAttributes redirectAttributes) {
        try {
            Optional<Pago> existente = pagoRepository.findById(id);
            if (existente.isPresent()) {
                Pago pagoActualizado = existente.get();
                pagoActualizado.setAlumnoId(pago.getAlumnoId());
                pagoActualizado.setMonto(pago.getMonto());
                pagoActualizado.setMetodo(pago.getMetodo());
                pagoActualizado.setFechaPago(pago.getFechaPago());
                pagoActualizado.setEstado(pago.getEstado());
                pagoActualizado.setReferencia(pago.getReferencia());
                pagoRepository.save(pagoActualizado);
                logger.info("Pago actualizado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Pago actualizado exitosamente.");
                return "redirect:/admin/pagos";
            } else {
                redirectAttributes.addFlashAttribute("error", "Pago no encontrado.");
                return "redirect:/admin/pagos";
            }
        } catch (Exception e) {
            logger.error("Error al actualizar pago: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el pago: " + e.getMessage());
            return "redirect:/admin/pagos/" + id + "/editar";
        }
    }

    // DELETE - Eliminar pago
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Pago> pago = pagoRepository.findById(id);
            if (pago.isPresent()) {
                pagoRepository.deleteById(id);
                logger.info("Pago eliminado: {}", id);
                redirectAttributes.addFlashAttribute("success", "Pago eliminado exitosamente.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Pago no encontrado.");
            }
        } catch (Exception e) {
            logger.error("Error al eliminar pago: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el pago.");
        }
        return "redirect:/admin/pagos";
    }
}

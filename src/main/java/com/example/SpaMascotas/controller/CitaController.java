package com.example.SpaMascotas.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.SpaMascotas.model.Cita;
import com.example.SpaMascotas.repository.CitaRepository;
import com.example.SpaMascotas.repository.MascotaRepository;
import com.example.SpaMascotas.repository.ServicioRepository;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Controlador de Citas.s
 *
 * GET /citas → lista todas las citas
 * GET /citas/nueva → formulario de alta
 * POST /citas/nueva → guarda nueva cita
 * POST /citas/{id}/cancelar → cancela una cita
 */
@Controller
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepo;
    @Autowired
    private MascotaRepository mascotaRepo;
    @Autowired
    private ServicioRepository servicioRepo;

    // ── Listar ──────────────────────────────────────────────────────────────
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("citas", citaRepo.findAll());
        return "citas/lista";
    }

    // ── Formulario nueva cita ────────────────────────────────────────────────
    @GetMapping("/nueva")
    public String nuevaForm(Model model) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("mascotas", mascotaRepo.findAll());
        model.addAttribute("servicios", servicioRepo.findAll());
        return "citas/form";
    }

    // ── Guardar nueva cita ───────────────────────────────────────────────────
    @PostMapping("/nueva")
    public String guardar(@ModelAttribute Cita cita) {
        cita.setEstado("PENDIENTE");
        citaRepo.save(cita);
        return "redirect:/citas";
    }

    // ── Cancelar cita ────────────────────────────────────────────────────────
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + id));
        cita.setEstado("CANCELADO");
        citaRepo.save(cita);
        return "redirect:/citas";
    }

    // ── Completar cita ───────────────────────────────────────────────────────
    @PostMapping("/{id}/completar")
    public String completar(@PathVariable Long id) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + id));
        cita.setEstado("COMPLETADO");
        citaRepo.save(cita);
        return "redirect:/citas";
    }

    // ── Iniciar cita ─────────────────────────────────────────────────────────
    @PostMapping("/{id}/iniciar")
    public String iniciar(@PathVariable Long id) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + id));
        cita.setEstado("EN_CURSO");
        citaRepo.save(cita);
        return "redirect:/citas";
    }

    // ── Reprogramar cita ─────────────────────────────────────────────────────
    @GetMapping("/{id}/reprogramar")
    public String reprogramarForm(@PathVariable Long id, Model model) {
        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + id));
        // Solo se puede reprogramar si está PENDIENTE o EN_CURSO
        if ("COMPLETADO".equals(cita.getEstado()) || "CANCELADO".equals(cita.getEstado())) {
            return "redirect:/citas";
        }
        model.addAttribute("cita", cita);
        return "citas/reprogramar";
    }

    @PostMapping("/{id}/reprogramar")
    public String reprogramar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nuevaFecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime nuevaHora,
            @RequestParam(required = false) String motivo) {

        Cita cita = citaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada: " + id));

        // Guardar la fecha anterior antes de pisar
        cita.setFechaAnterior(cita.getFecha());
        cita.setHoraAnterior(cita.getHora());
        cita.setMotivoReprogramacion(motivo);
        cita.setVecesReprogramada(
            cita.getVecesReprogramada() == null ? 1 : cita.getVecesReprogramada() + 1
        );

        // Aplicar la nueva fecha
        cita.setFecha(nuevaFecha);
        cita.setHora(nuevaHora);
        cita.setEstado("PENDIENTE"); // vuelve a pendiente si estaba EN_CURSO

        citaRepo.save(cita);
        return "redirect:/citas";
    }
}

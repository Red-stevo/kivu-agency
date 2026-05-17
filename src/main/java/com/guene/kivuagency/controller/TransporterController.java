package com.guene.kivuagency.controller;

import com.guene.kivuagency.entity.Transporter;
import com.guene.kivuagency.enums.VehicleType;
import com.guene.kivuagency.service.TransporterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/transporters")
@RequiredArgsConstructor
public class TransporterController {

    private final TransporterService transporterService;

    @GetMapping
    public String showTransportersPage(Model model) {
        List<Transporter> all = transporterService.getAllActiveTransporters();
        model.addAttribute("activePage", "transporters");
        model.addAttribute("transporters", all);
        model.addAttribute("totalTransporters", all.size());
        model.addAttribute("activeCount", all.stream().filter(Transporter::isActive).count());
        model.addAttribute("totalCapacity", all.stream().filter(Transporter::isActive).mapToDouble(Transporter::getCapacityKg).sum());
        return "admin/transporters/index";
    }

    @PostMapping("/save")
    public String saveTransporter(@RequestParam String name,
                                  @RequestParam String phoneNumber,
                                  @RequestParam String vehicleType,
                                  @RequestParam double capacity,
                                  RedirectAttributes ra) {
        try {
            VehicleType type = VehicleType.valueOf(vehicleType.toUpperCase());
            transporterService.createTransporter(name, phoneNumber, type, capacity);
            ra.addFlashAttribute("successMessage", "Transporter saved!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/transporters";
    }

    @PostMapping("/update")
    public String updateTransporter(@RequestParam Long id,
                                    @RequestParam String name,
                                    @RequestParam String phoneNumber,
                                    @RequestParam String vehicleType,
                                    @RequestParam double capacity,
                                    @RequestParam(defaultValue = "true") boolean active,
                                    RedirectAttributes ra) {
        try {
            VehicleType type = VehicleType.valueOf(vehicleType.toUpperCase());
            transporterService.updateTransporter(id, name, phoneNumber, type, capacity, active);
            ra.addFlashAttribute("successMessage", "Transporter updated!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/transporters";
    }

    @GetMapping("/delete/{id}")
    public String deleteTransporter(@PathVariable Long id, RedirectAttributes ra) {
        try {
            transporterService.deleteTransporter(id);
            ra.addFlashAttribute("successMessage", "Transporter deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/transporters";
    }
}

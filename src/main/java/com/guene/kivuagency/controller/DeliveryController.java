package com.guene.kivuagency.controller;

import com.guene.kivuagency.dto.DeliveryAdminDTO;
import com.guene.kivuagency.entity.PricingConfig;
import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.service.DeliveryService;
import com.guene.kivuagency.service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final PricingService pricingService;

    @GetMapping
    public String showDeliveriesPage(Model model) {
        List<DeliveryAdminDTO> deliveries = deliveryService.getAdminDeliveries();
        model.addAttribute("activePage", "deliveries");
        model.addAttribute("deliveries", deliveries);

        // Stats
        model.addAttribute("totalDeliveries", deliveries.size());
        model.addAttribute("pendingCount", deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryRequestStatus.PENDING_PAYMENT).count());
        model.addAttribute("inProgressCount", deliveries.stream()
                .filter(d ->
                        d.getStatus() == DeliveryRequestStatus.ASSIGNED || d.getStatus() == DeliveryRequestStatus.IN_PROGRESS).count());
        model.addAttribute("completedCount", deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryRequestStatus.DELIVERED).count());
        model.addAttribute("pricingConfigs", pricingService.getAll());
        model.addAttribute("allStatuses", DeliveryRequestStatus.values());

        return "admin/deliveries/index";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Long deliveryId,
                               @RequestParam String status,
                               RedirectAttributes ra) {
        try {
            deliveryService.updateStatus(deliveryId, status);
            ra.addFlashAttribute("successMessage", "Status updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }

    @PostMapping("/update-pricing")
    public String updatePricing(@RequestParam Map<String, String> params, RedirectAttributes ra) {
        try {
            List<PricingConfig> configs = new ArrayList<>();
            configs.add(new PricingConfig("BASE_FARE", new BigDecimal(params.get("baseFare"))));
            configs.add(new PricingConfig("PRICE_PER_KG", new BigDecimal(params.get("pricePerKg"))));
            configs.add(new PricingConfig("PRICE_PER_KM", new BigDecimal(params.get("pricePerKm"))));
            pricingService.updateAll(configs);
            ra.addFlashAttribute("successMessage", "Pricing updated.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }
}
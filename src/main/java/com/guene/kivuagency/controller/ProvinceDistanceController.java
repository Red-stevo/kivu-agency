package com.guene.kivuagency.controller;

import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.repository.ProvinceDistanceRepository;
import com.guene.kivuagency.service.ProvinceDistanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/distances")
@RequiredArgsConstructor
@Slf4j
public class ProvinceDistanceController {

    private final ProvinceDistanceService provinceDistanceService;
    private final LocationRepository locationRepository;
    private final ProvinceDistanceRepository provinceDistanceRepository;

    @PostMapping("/province/save")
    public String saveProvinceDistance(@RequestParam Long fromId,
                                       @RequestParam Long toId,
                                       @RequestParam Double distanceKm,
                                       RedirectAttributes ra) {
        try {
            provinceDistanceService.addProvinceDistance(fromId, toId, distanceKm);
            ra.addFlashAttribute("successMessage", "Province distance saved!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/admin/locations#province-distances";
    }

    @GetMapping("/province/delete/{id}")
    public String deleteProvinceDistance(@PathVariable Long id, RedirectAttributes ra) {
        provinceDistanceRepository.deleteById(id);
        ra.addFlashAttribute("successMessage", "Province distance deleted.");
        return "redirect:/admin/locations#province-distances";
    }

    @GetMapping("/provinces")
    @ResponseBody
    public List<Location> getProvinces() {
        return locationRepository.findByType(LocationType.PROVINCE);
    }
}

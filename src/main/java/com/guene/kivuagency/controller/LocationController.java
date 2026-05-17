package com.guene.kivuagency.controller;


import com.guene.kivuagency.entity.Location;
import com.guene.kivuagency.enums.LocationType;
import com.guene.kivuagency.repository.LocationRepository;
import com.guene.kivuagency.repository.ProvinceDistanceRepository;
import com.guene.kivuagency.service.LocationService;
import com.guene.kivuagency.service.ProvinceDistanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {

    private final LocationService locationService;

    private final LocationRepository locationRepository;

    private final ProvinceDistanceService provinceDistanceService;

    @GetMapping
    public String showLocationsPage(Model model) {
        model.addAttribute("activePage", "locations");
        model.addAttribute("locations", locationService.getAllLocationsWithPaths());
        model.addAttribute("provinces", locationRepository.findByType(LocationType.PROVINCE));
        model.addAttribute("provinceDistances", provinceDistanceService.getAllProvinceDistances());
        return "admin/locations/index";
    }



    @PostMapping("/save")
    public String saveLocation(@RequestParam String name,
                               @RequestParam String type,
                               @RequestParam(required = false) Long parentId,
                               RedirectAttributes redirectAttributes) {
        try {
            log.info("{}, {}, {} ", name, type, parentId);
            locationService.createLocation(name, type, parentId);
            redirectAttributes.addFlashAttribute("successMessage", "Location saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        // Redirect back to the combined page
        return "redirect:/admin/locations";
    }


    @GetMapping("/byType")
    @ResponseBody
    public List<Location> getLocationsByType(@RequestParam String type) {
        return locationService.getLocationsByType(type);
    }



    @PostMapping("/update-distance-from-parent")
    @ResponseBody
    public ResponseEntity<String> updateDistanceFromParent(@RequestParam Long id,
                                                           @RequestParam Double distance) {
        try {
            locationService.updateDistanceFromParent(id, distance);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
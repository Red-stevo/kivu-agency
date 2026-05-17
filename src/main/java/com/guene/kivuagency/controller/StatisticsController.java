package com.guene.kivuagency.controller;

import com.guene.kivuagency.enums.DeliveryRequestStatus;
import com.guene.kivuagency.enums.VehicleType;
import com.guene.kivuagency.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;


    @GetMapping
    public String showStatisticsPage(Model model) {
        model.addAttribute("activePage", "statistics");


        Map<LocalDate, Long> daily = statisticsService.deliveriesPerDayLast30Days();
        model.addAttribute("dailyLabels", daily.keySet().stream().map(LocalDate::toString).collect(Collectors.toList()));
        model.addAttribute("dailyCounts", daily.values());
        long totalDeliveries = daily.values().stream().mapToLong(Long::longValue).sum();
        model.addAttribute("totalDeliveries", totalDeliveries);


        Map<DeliveryRequestStatus, Long> statusDist = statisticsService.statusDistribution();
        model.addAttribute("statusLabels", statusDist.keySet().stream().map(DeliveryRequestStatus::getDisplayName).collect(Collectors.toList()));
        model.addAttribute("statusCounts", statusDist.values());


        Map<VehicleType, Double> revenue = statisticsService.revenueByVehicleType();
        model.addAttribute("revenueLabels", revenue.keySet().stream().map(Enum::name).collect(Collectors.toList()));
        model.addAttribute("revenueValues", revenue.values());
        double totalRevenue = revenue.values().stream().mapToDouble(Double::doubleValue).sum();
        model.addAttribute("totalRevenue", totalRevenue);


        Map<String, Long> transporters = statisticsService.topTransporters();
        model.addAttribute("transporterLabels", transporters.keySet());
        model.addAttribute("transporterCounts", transporters.values());

        return "admin/statistics/index";
    }

    @GetMapping("/download-report")
    public ResponseEntity<byte[]> downloadReport() {
        String csv = statisticsService.generateCsvReport();
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "kivu_report_" + LocalDate.now() + ".csv");
        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }
}


package com.ecometrics.controller;

import com.ecometrics.service.CarbonCalculationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/carbon")
public class CarbonController {

    private final CarbonCalculationService carbonService;

    public CarbonController(CarbonCalculationService carbonService) {
        this.carbonService = carbonService;
    }

    // Total Carbon Emission
    @GetMapping("/total")
    public ResponseEntity<?> getTotalEmission(HttpSession session) {

        Integer companyId =
                (Integer) session.getAttribute("companyId");

        String role =
                (String) session.getAttribute("role");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login as Company Admin!"));
        }

        BigDecimal totalEmission =
                carbonService.calculateTotalEmission(companyId);

        return ResponseEntity.ok(Map.of(
                "totalEmission", totalEmission,
                "unit", "kg CO2e",
                "message", "Carbon emission calculated successfully!"
        ));
    }

    // Category-wise Carbon Emission
    @GetMapping("/categories")
    public ResponseEntity<?> getCategoryEmission(HttpSession session) {

        Integer companyId =
                (Integer) session.getAttribute("companyId");

        String role =
                (String) session.getAttribute("role");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login as Company Admin!"));
        }

        Map<String, BigDecimal> categoryEmissions =
                carbonService.calculateCategoryEmission(companyId);

        return ResponseEntity.ok(categoryEmissions);
    }
}

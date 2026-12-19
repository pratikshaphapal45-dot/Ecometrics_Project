
package com.ecometrics.controller;

import com.ecometrics.service.RecommendationService;
import com.ecometrics.entity.Recommendation;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public ResponseEntity<?> getRecommendations(HttpSession session) {

        Integer companyId = (Integer) session.getAttribute("companyId");
        String role = (String) session.getAttribute("role");

        if (companyId == null || role == null) {
            return ResponseEntity.status(401)
                    .body("Please login first!");
        }

        if (!"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(403)
                    .body("Access denied!");
        }

        List<Recommendation> recommendations =
                recommendationService.getCompanyRecommendations(companyId);

        return ResponseEntity.ok(recommendations);
    }
}

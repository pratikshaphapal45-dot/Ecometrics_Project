
package com.ecometrics.controller;

import com.ecometrics.entity.ActivityRecord;
import com.ecometrics.repository.ActivityRecordRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityRecordRepository activityRepository;

    public ActivityController(ActivityRecordRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    // Get Industry-wise Categories
    @GetMapping("/categories")
    public ResponseEntity<?> getCategories(HttpSession session) {

        Integer companyId = (Integer) session.getAttribute("companyId");
        String role = (String) session.getAttribute("role");
        String industryType = (String) session.getAttribute("industryType");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login as Company Admin!"));
        }

        List<String> categories;

        switch (industryType == null ? "" : industryType) {

            case "IT":
                categories = List.of(
                        "Office Electricity",
                        "Server/Data Center Energy",
                        "Employee Transport",
                        "Air Travel",
                        "Water Consumption",
                        "E-waste",
                        "Paper Consumption",
                        "Office Food & Operations"
                );
                break;

            case "Manufacturing":
                categories = List.of(
                        "Machinery Electricity",
                        "Boiler Fuel",
                        "Raw Material Transport",
                        "Water Consumption",
                        "Industrial Waste",
                        "Production Process Emissions",
                        "Packaging Materials",
                        "Employee Transport"
                );
                break;

            case "Healthcare":
                categories = List.of(
                        "Medical Equipment",
                        "Electricity Consumption",
                        "Medical Gas Consumption",
                        "Transportation",
                        "Biomedical Waste",
                        "General Waste",
                        "Water Consumption",
                        "Refrigeration & Cooling",
                        "Laundry & Cleaning"
                );
                break;

            case "Hospitality":
                categories = List.of(
                        "Electricity Consumption",
                        "Water Consumption",
                        "Food & Kitchen",
                        "Guest Accommodation",
                        "Laundry Management",
                        "Waste Management",
                        "Transportation",
                        "Refrigeration & Cooling",
                        "Hotel Resources"
                );
                break;

            default:
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid Industry Type!"));
        }

        return ResponseEntity.ok(Map.of(
                "industryType", industryType,
                "categories", categories
        ));
    }

    // Save Activity
    @PostMapping
    public ResponseEntity<?> saveActivity(
            @RequestBody ActivityRecord activity,
            HttpSession session) {

        Integer companyId = (Integer) session.getAttribute("companyId");
        String role = (String) session.getAttribute("role");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login as Company Admin!"));
        }

        if (activity.getCategory() == null
                || activity.getCategory().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please select Activity Category!"));
        }

        String category = activity.getCategory().toLowerCase();

        boolean isTransport = category.contains("transport");
        boolean isMedicalGas = category.equals("medical gas consumption");

        // Validate Quantity
        if (activity.getQuantity() == null
                || activity.getQuantity().signum() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please enter valid Quantity!"));
        }

        // Validate Transport fields
        if (isTransport) {

            if (activity.getVehicleType() == null
                    || activity.getVehicleType().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please select Vehicle Type!"));
            }

            if (activity.getFuelType() == null
                    || activity.getFuelType().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please select Fuel Type!"));
            }

            if (activity.getPassengerCount() == null
                    || activity.getPassengerCount() < 1) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please enter valid Passenger Count!"));
            }

        } else {
            activity.setVehicleType(null);
            activity.setFuelType(null);
            activity.setPassengerCount(null);
        }

        // Validate Medical Gas
        if (isMedicalGas) {

            if (activity.getGasType() == null
                    || activity.getGasType().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please select Medical Gas Type!"));
            }

            // Medical gas quantity is stored in kg
            activity.setUnit("kg");

        } else {
            activity.setGasType(null);
        }

        // Set company from session
        activity.setCompanyId(companyId);
        activity.setActivityId(null);

        ActivityRecord saved = activityRepository.save(activity);

        return ResponseEntity.ok(Map.of(
                "message", "Activity saved successfully!",
                "activityId", saved.getActivityId()
        ));
    }

    // Get Activities of Logged-in Company
    @GetMapping
    public ResponseEntity<?> getActivities(HttpSession session) {

        Integer companyId = (Integer) session.getAttribute("companyId");
        String role = (String) session.getAttribute("role");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Please login as Company Admin!"));
        }

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        return ResponseEntity.ok(activities);
    }
}

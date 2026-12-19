
package com.ecometrics.controller;

import com.ecometrics.entity.CarbonReport;
import com.ecometrics.service.CarbonReportService;
import com.ecometrics.repository.CarbonReportRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class CarbonReportController {

    private final CarbonReportService reportService;
    private final CarbonReportRepository reportRepository;

    public CarbonReportController(
            CarbonReportService reportService,
            CarbonReportRepository reportRepository) {

        this.reportService = reportService;
        this.reportRepository = reportRepository;
    }

    private Integer getCompanyId(HttpSession session) {

        Integer companyId =
                (Integer) session.getAttribute("companyId");

        String role = (String) session.getAttribute("role");

        if (companyId == null || !"COMPANY_ADMIN".equals(role)) {
            return null;
        }

        return companyId;
    }

    @PostMapping("/monthly")
    public ResponseEntity<?> generateMonthlyReport(
            @RequestParam String month,
            @RequestParam Integer year,
            HttpSession session) {

        Integer companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login as Company Admin!");
        }

        if (!month.matches("0?[1-9]|1[0-2]")) {
            return ResponseEntity.badRequest()
                    .body("Invalid month. Enter 1 to 12.");
        }

        if (year < 2000 || year > 2100) {
            return ResponseEntity.badRequest()
                    .body("Invalid year.");
        }

        CarbonReport report =
                reportService.generateMonthlyReport(
                        companyId, month, year
                );

        return ResponseEntity.ok(report);
    }

    @PostMapping("/yearly")
    public ResponseEntity<?> generateYearlyReport(
            @RequestParam Integer year,
            HttpSession session) {

        Integer companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login as Company Admin!");
        }

        if (year < 2000 || year > 2100) {
            return ResponseEntity.badRequest()
                    .body("Invalid year.");
        }

        CarbonReport report =
                reportService.generateYearlyReport(
                        companyId, year
                );

        return ResponseEntity.ok(report);
    }

    @GetMapping
    public ResponseEntity<?> getCompanyReports(
            HttpSession session) {

        Integer companyId = getCompanyId(session);

        if (companyId == null) {
            return ResponseEntity.status(401)
                    .body("Please login as Company Admin!");
        }

        List<CarbonReport> reports =
                reportRepository.findByCompanyId(companyId);

        return ResponseEntity.ok(reports);
    }
}

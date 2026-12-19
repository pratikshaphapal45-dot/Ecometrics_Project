
package com.ecometrics.service;

import com.ecometrics.entity.ActivityRecord;
import com.ecometrics.entity.CarbonReport;
import com.ecometrics.entity.EmissionFactor;

import com.ecometrics.repository.ActivityRecordRepository;
import com.ecometrics.repository.CarbonReportRepository;
import com.ecometrics.repository.EmissionFactorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CarbonReportService {

    private final ActivityRecordRepository activityRepository;
    private final EmissionFactorRepository factorRepository;
    private final CarbonReportRepository reportRepository;

    public CarbonReportService(
            ActivityRecordRepository activityRepository,
            EmissionFactorRepository factorRepository,
            CarbonReportRepository reportRepository) {

        this.activityRepository = activityRepository;
        this.factorRepository = factorRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional
    public CarbonReport generateMonthlyReport(
            Integer companyId,
            String month,
            Integer year) {

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        BigDecimal totalEmission = BigDecimal.ZERO;

        for (ActivityRecord activity : activities) {

            if (!month.equals(activity.getActivityMonth())
                    || !Integer.valueOf(year).equals(
                            activity.getActivityYear())) {
                continue;
            }

            Optional<EmissionFactor> factor =
                    factorRepository.findByCategoryAndUnit(
                            activity.getCategory(),
                            activity.getUnit()
                    );

            if (factor.isPresent()) {

                BigDecimal emission =
                        activity.getQuantity().multiply(
                                factor.get().getEmissionFactor()
                        );

                totalEmission = totalEmission.add(emission);
            }
        }

        Optional<CarbonReport> existingReport =
                reportRepository.findByCompanyIdAndReportMonthAndReportYear(
                        companyId, month, year
                );

        CarbonReport report = existingReport.orElseGet(
                CarbonReport::new
        );

        report.setCompanyId(companyId);
        report.setReportMonth(month);
        report.setReportYear(year);
        report.setTotalEmissions(
                totalEmission.setScale(2, java.math.RoundingMode.HALF_UP)
        );
        report.setGeneratedAt(LocalDateTime.now());

        return reportRepository.save(report);
    }

    @Transactional
    public CarbonReport generateYearlyReport(
            Integer companyId,
            Integer year) {

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        BigDecimal totalEmission = BigDecimal.ZERO;

        for (ActivityRecord activity : activities) {

            if (!Integer.valueOf(year).equals(
                    activity.getActivityYear())) {
                continue;
            }

            Optional<EmissionFactor> factor =
                    factorRepository.findByCategoryAndUnit(
                            activity.getCategory(),
                            activity.getUnit()
                    );

            if (factor.isPresent()) {

                BigDecimal emission =
                        activity.getQuantity().multiply(
                                factor.get().getEmissionFactor()
                        );

                totalEmission = totalEmission.add(emission);
            }
        }

        Optional<CarbonReport> existingReport =
                reportRepository.findByCompanyIdAndReportMonthAndReportYear(
                        companyId, "Yearly", year
                );

        CarbonReport report = existingReport.orElseGet(
                CarbonReport::new
        );

        report.setCompanyId(companyId);
        report.setReportMonth("Yearly");
        report.setReportYear(year);
        report.setTotalEmissions(
                totalEmission.setScale(2, java.math.RoundingMode.HALF_UP)
        );
        report.setGeneratedAt(LocalDateTime.now());

        return reportRepository.save(report);
    }
}

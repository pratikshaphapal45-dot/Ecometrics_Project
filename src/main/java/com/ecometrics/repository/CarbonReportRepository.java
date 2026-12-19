
package com.ecometrics.repository;

import com.ecometrics.entity.CarbonReport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarbonReportRepository
        extends JpaRepository<CarbonReport, Integer> {

    List<CarbonReport> findByCompanyId(Integer companyId);

    Optional<CarbonReport> findByCompanyIdAndReportMonthAndReportYear(
            Integer companyId,
            String reportMonth,
            Integer reportYear
    );

    List<CarbonReport> findByCompanyIdAndReportYear(
            Integer companyId,
            Integer reportYear
    );
}

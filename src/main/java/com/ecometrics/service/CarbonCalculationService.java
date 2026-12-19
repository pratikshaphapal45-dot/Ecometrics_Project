
package com.ecometrics.service;

import com.ecometrics.entity.ActivityRecord;
import com.ecometrics.repository.ActivityRecordRepository;
import com.ecometrics.repository.EmissionFactorRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarbonCalculationService {

    private final ActivityRecordRepository activityRepository;
    private final EmissionFactorRepository factorRepository;

    // Intracity Bus: kg CO2 per passenger-km
    private static final BigDecimal BUS_EMISSION_FACTOR =
            new BigDecimal("0.015161");

    // Grid Electricity: kg CO2e per kWh
    private static final BigDecimal ELECTRICITY_FACTOR =
            new BigDecimal("0.675");

    // Diesel combustion: kg CO2 per litre
    private static final BigDecimal DIESEL_FACTOR =
            new BigDecimal("2.6769");

    // Medium diesel truck (5-12 tonne GVW):
    // kg CO2e per tonne-km, Tank-to-Wheel
    private static final BigDecimal TRUCK_EMISSION_FACTOR =
            new BigDecimal("0.1075");

    public CarbonCalculationService(
            ActivityRecordRepository activityRepository,
            EmissionFactorRepository factorRepository) {

        this.activityRepository = activityRepository;
        this.factorRepository = factorRepository;
    }

    // Common emission calculation
    private BigDecimal calculateEmission(ActivityRecord activity) {

        if (activity.getCategory() == null
                || activity.getQuantity() == null
                || activity.getUnit() == null) {

            return BigDecimal.ZERO;
        }

        String category =
                activity.getCategory().toLowerCase();

        String unit = activity.getUnit();

        // 1. Employee Transport - Bus
        if (category.contains("transport")
                && "Bus".equalsIgnoreCase(activity.getVehicleType())
                && "km".equalsIgnoreCase(unit)) {

            Integer passengers = activity.getPassengerCount();

            if (passengers == null || passengers <= 0) {
                return BigDecimal.ZERO;
            }

            return activity.getQuantity()
                    .multiply(BigDecimal.valueOf(passengers))
                    .multiply(BUS_EMISSION_FACTOR);
        }

        // 2. IT - Office Electricity
        // One electricity unit = one kWh
        if ("office electricity".equalsIgnoreCase(
                    activity.getCategory())
                && "units".equalsIgnoreCase(unit)) {

            return activity.getQuantity()
                    .multiply(ELECTRICITY_FACTOR);
        }

        // 3. IT - Employee Transport using Diesel
        // Based on actual diesel consumed in litres
        if ("employee transport".equalsIgnoreCase(
                    activity.getCategory())
                && "Diesel".equalsIgnoreCase(activity.getFuelType())
                && "litres".equalsIgnoreCase(unit)) {

            return activity.getQuantity()
                    .multiply(DIESEL_FACTOR);
        }

        // 4. Manufacturing - Raw Material Transport
        // Distance x Load (tonnes) x Truck emission factor
        if ("raw material transport".equalsIgnoreCase(
                    activity.getCategory())
                && "Truck".equalsIgnoreCase(activity.getVehicleType())
                && "Diesel".equalsIgnoreCase(activity.getFuelType())
                && "km".equalsIgnoreCase(unit)) {

            BigDecimal load = activity.getLoadTonnes();

            if (load == null
                    || load.compareTo(BigDecimal.ZERO) <= 0) {

                return BigDecimal.ZERO;
            }

            return activity.getQuantity()
                    .multiply(load)
                    .multiply(TRUCK_EMISSION_FACTOR);
        }

        // 5. Manufacturing - Boiler Fuel (Diesel)
        if ("boiler fuel".equalsIgnoreCase(
                    activity.getCategory())
                && "Diesel".equalsIgnoreCase(activity.getFuelType())
                && "litres".equalsIgnoreCase(unit)) {

            return activity.getQuantity()
                    .multiply(DIESEL_FACTOR);
        }

        // 6. Hospital - Medical Equipment
        if ("medical equipment".equalsIgnoreCase(
                    activity.getCategory())
                && "kWh".equalsIgnoreCase(unit)) {

            return activity.getQuantity()
                    .multiply(ELECTRICITY_FACTOR);
        }

        // 7. Manufacturing - Machinery Electricity
        if ("machinery electricity".equalsIgnoreCase(
                    activity.getCategory())
                && "units".equalsIgnoreCase(unit)) {

            return activity.getQuantity()
                    .multiply(ELECTRICITY_FACTOR);
        }

        // 8. Medical Gas
        // Requires verified gas-specific methodology
        if (category.contains("medical gas")) {
            return BigDecimal.ZERO;
        }

        // 9. Laundry & Cleaning
        // Requires electricity/fuel consumption data
        if (category.contains("laundry")) {
            return BigDecimal.ZERO;
        }

        // 10. Water Consumption
        // Requires verified water-source-specific factor
        if (category.contains("water consumption")) {
            return BigDecimal.ZERO;
        }

        // 11. Existing database emission factors
        var factor = factorRepository.findByCategoryAndUnit(
                activity.getCategory(),
                activity.getUnit()
        );

        if (factor.isPresent()) {

            return activity.getQuantity().multiply(
                    factor.get().getEmissionFactor()
            );
        }

        return BigDecimal.ZERO;
    }

    // Calculate Total Carbon Emission
    public BigDecimal calculateTotalEmission(Integer companyId) {

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        BigDecimal totalEmission = BigDecimal.ZERO;

        for (ActivityRecord activity : activities) {

            BigDecimal emission = calculateEmission(activity);

            totalEmission = totalEmission.add(emission);
        }

        return totalEmission.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    // Calculate Category-wise Emission
    public Map<String, BigDecimal> calculateCategoryEmission(
            Integer companyId) {

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        Map<String, BigDecimal> categoryEmissions =
                new LinkedHashMap<>();

        for (ActivityRecord activity : activities) {

            BigDecimal emission = calculateEmission(activity);

            if (emission.compareTo(BigDecimal.ZERO) > 0) {

                categoryEmissions.merge(
                        activity.getCategory(),
                        emission,
                        BigDecimal::add
                );
            }
        }

        categoryEmissions.replaceAll(
                (category, emission) ->
                        emission.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
        );

        return categoryEmissions;
    }
}


package com.ecometrics.service;

import com.ecometrics.entity.ActivityRecord;
import com.ecometrics.entity.Recommendation;
import com.ecometrics.repository.ActivityRecordRepository;
import com.ecometrics.repository.RecommendationRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private final ActivityRecordRepository activityRepository;
    private final RecommendationRepository recommendationRepository;

    public RecommendationService(
            ActivityRecordRepository activityRepository,
            RecommendationRepository recommendationRepository) {

        this.activityRepository = activityRepository;
        this.recommendationRepository = recommendationRepository;
    }

    public List<Recommendation> getCompanyRecommendations(Integer companyId) {

        List<ActivityRecord> activities =
                activityRepository.findByCompanyId(companyId);

        Map<String, Recommendation> result = new LinkedHashMap<>();

        for (ActivityRecord activity : activities) {

            if (activity.getCategory() == null) {
                continue;
            }

            String category = activity.getCategory().toLowerCase();

            // Electricity and Energy
            if (category.contains("electricity")
                    || category.contains("energy")
                    || category.contains("server")
                    || category.contains("equipment")
                    || category.contains("refrigeration")
                    || category.contains("cooling")) {

                addRecommendations(result, "Electricity",
                        "Use energy-efficient LED lighting and switch off unused equipment.",
                        "HIGH");

                addRecommendations(result, "Electricity",
                        "Install energy-efficient equipment and regularly monitor electricity consumption.",
                        "MEDIUM");
            }

            // Transport
            if (category.contains("transport")
                    || category.contains("travel")) {

                addRecommendations(result, "Transport",
                        "Encourage public transport, employee buses and carpooling.",
                        "HIGH");

                addRecommendations(result, "Transport",
                        "Plan efficient routes and maintain vehicles regularly.",
                        "MEDIUM");
            }

            // Business Travel
            if (category.contains("air travel")) {

                addRecommendations(result, "Business Travel",
                        "Prefer virtual meetings instead of unnecessary air travel.",
                        "HIGH");
            }

            // Fuel
            if (category.contains("fuel")
                    || category.contains("boiler")) {

                addRecommendations(result, "Fuel",
                        "Use energy-efficient boilers and maintain them regularly.",
                        "HIGH");

                addRecommendations(result, "Fuel",
                        "Explore cleaner fuel alternatives where technically suitable.",
                        "MEDIUM");
            }

            // Water
            if (category.contains("water")) {

                addRecommendations(result, "Water",
                        "Install water-efficient taps and repair leaks immediately.",
                        "MEDIUM");

                addRecommendations(result, "Water",
                        "Reuse treated wastewater wherever possible.",
                        "HIGH");
            }

            // Waste
            if (category.contains("waste")
                    || category.contains("packaging")
                    || category.contains("e-waste")) {

                addRecommendations(result, "Waste",
                        "Segregate waste and send recyclable materials to authorized recyclers.",
                        "HIGH");

                addRecommendations(result, "Waste",
                        "Reduce single-use materials and improve waste management practices.",
                        "MEDIUM");
            }

            // Purchased Goods and Paper
            if (category.contains("food")
                    || category.contains("goods")
                    || category.contains("paper")
                    || category.contains("raw material")
                    || category.contains("production process")) {

                addRecommendations(result, "Purchased Goods",
                        "Choose sustainable suppliers and reduce unnecessary material consumption.",
                        "MEDIUM");
            }

            // Medical Gas
            if (category.contains("medical gas")) {

                addRecommendations(result, "Medical Gas",
                        "Regularly inspect medical gas pipelines and equipment to prevent leaks.",
                        "HIGH");

                addRecommendations(result, "Medical Gas",
                        "Monitor medical gas usage and maintain accurate consumption records.",
                        "MEDIUM");
            }

            // Laundry
            if (category.contains("laundry")
                    || category.contains("cleaning")) {

                addRecommendations(result, "Laundry",
                        "Use energy-efficient washing machines and optimize washing loads.",
                        "HIGH");

                addRecommendations(result, "Laundry",
                        "Use water-efficient laundry systems and suitable low-temperature washing cycles.",
                        "MEDIUM");
            }

            // Healthcare-specific waste
            if (category.contains("biomedical")) {

                addRecommendations(result, "Biomedical Waste",
                        "Segregate biomedical waste using the appropriate color-coded containers.",
                        "HIGH");

                addRecommendations(result, "Biomedical Waste",
                        "Ensure biomedical waste is handled and disposed of through authorized facilities.",
                        "HIGH");
            }

            if (category.contains("general waste")) {

                addRecommendations(result, "General Waste",
                        "Separate recyclable, organic and non-recyclable general waste.",
                        "MEDIUM");
            }

            // Hospitality
            if (category.contains("guest accommodation")
                    || category.contains("hotel resources")) {

                addRecommendations(result, "Hospitality",
                        "Use energy-efficient appliances and encourage responsible resource use by guests.",
                        "MEDIUM");
            }

            if (category.contains("food & kitchen")) {

                addRecommendations(result, "Food",
                        "Reduce food waste through better meal planning and food storage.",
                        "HIGH");
            }

            if (category.contains("industrial")) {

                addRecommendations(result, "Industrial Waste",
                        "Reuse and recycle industrial by-products wherever safely possible.",
                        "HIGH");
            }
        }

        return new ArrayList<>(result.values());
    }

    private void addRecommendations(
            Map<String, Recommendation> result,
            String category,
            String message,
            String impact) {

        // Check existing database recommendations first
        List<Recommendation> databaseRecommendations =
                recommendationRepository.findByCategory(category);

        if (databaseRecommendations != null
                && !databaseRecommendations.isEmpty()) {

            for (Recommendation recommendation : databaseRecommendations) {
                String key = recommendation.getCategory() + "|"
                        + recommendation.getRecommendationText();

                result.putIfAbsent(key, recommendation);
            }

        } else {

            // Fallback recommendation
            Recommendation recommendation = new Recommendation();

            recommendation.setCategory(category);
            recommendation.setRecommendationText(message);
            recommendation.setImpactLevel(impact);

            String key = category + "|" + message;

            result.putIfAbsent(key, recommendation);
        }
    }
}

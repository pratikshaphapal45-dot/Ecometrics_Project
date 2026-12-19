
package com.ecometrics.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "emission_factors")
public class EmissionFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "factor_id")
    private Integer factorId;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "activity_type", length = 150)
    private String activityType;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit;

    @Column(name = "emission_factor", nullable = false, precision = 12, scale = 6)
    private BigDecimal emissionFactor;

    @Column(name = "source_name", length = 200)
    private String sourceName;

    public EmissionFactor() {
    }

    public Integer getFactorId() {
        return factorId;
    }

    public void setFactorId(Integer factorId) {
        this.factorId = factorId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getEmissionFactor() {
        return emissionFactor;
    }

    public void setEmissionFactor(BigDecimal emissionFactor) {
        this.emissionFactor = emissionFactor;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }
}

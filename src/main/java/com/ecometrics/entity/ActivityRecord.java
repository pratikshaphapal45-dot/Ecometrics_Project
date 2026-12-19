
package com.ecometrics.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_records")
public class ActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activity_id")
    private Integer activityId;

    @Column(name = "company_id", nullable = false)
    private Integer companyId;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "activity_name", length = 150)
    private String activityName;

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;

    @Column(name = "fuel_type", length = 50)
    private String fuelType;

    @Column(name = "passenger_count")
    private Integer passengerCount;

    @Column(name = "load_tonnes", precision = 10, scale = 2)
    private BigDecimal loadTonnes;

    @Column(name = "gas_type", length = 100)
    private String gasType;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "activity_month", length = 20)
    private String activityMonth;

    @Column(name = "activity_year")
    private Integer activityYear;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public ActivityRecord() {
    }

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public Integer getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(Integer passengerCount) {
        this.passengerCount = passengerCount;
    }

    public BigDecimal getLoadTonnes() {
        return loadTonnes;
    }

    public void setLoadTonnes(BigDecimal loadTonnes) {
        this.loadTonnes = loadTonnes;
    }

    public String getGasType() {
        return gasType;
    }

    public void setGasType(String gasType) {
        this.gasType = gasType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getActivityMonth() {
        return activityMonth;
    }

    public void setActivityMonth(String activityMonth) {
        this.activityMonth = activityMonth;
    }

    public Integer getActivityYear() {
        return activityYear;
    }

    public void setActivityYear(Integer activityYear) {
        this.activityYear = activityYear;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

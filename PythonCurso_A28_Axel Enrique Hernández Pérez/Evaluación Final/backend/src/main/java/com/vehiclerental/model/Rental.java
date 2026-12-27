package com.vehiclerental.model;

import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que registra el contrato de renta y el resultado de su devolucion.
 */
@Entity
@Table(name = "rentals")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rental_code", nullable = false, unique = true, length = 30)
    private String rentalCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_employee_id")
    private Employee returnEmployee;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "expected_end_date", nullable = false)
    private LocalDate expectedEndDate;

    @Column(name = "actual_return_date")
    private LocalDate actualReturnDate;

    @Column(name = "daily_rate_applied", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRateApplied;

    @Column(name = "planned_days", nullable = false)
    private Integer plannedDays;

    @Column(name = "estimated_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedTotal;

    @Column(name = "late_fee_applied", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFeeApplied = BigDecimal.ZERO;

    @Column(name = "final_total", precision = 10, scale = 2)
    private BigDecimal finalTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_status_at_start", nullable = false, length = 30)
    private VehicleStatus vehicleStatusAtStart = VehicleStatus.AVAILABLE;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_status_at_return", length = 30)
    private VehicleStatus vehicleStatusAtReturn;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RentalStatus status = RentalStatus.ACTIVE;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Rental() {
    }

    private Rental(Builder builder) {
        this.id = builder.id;
        this.rentalCode = builder.rentalCode;
        this.customer = builder.customer;
        this.vehicle = builder.vehicle;
        this.employee = builder.employee;
        this.returnEmployee = builder.returnEmployee;
        this.startDate = builder.startDate;
        this.expectedEndDate = builder.expectedEndDate;
        this.actualReturnDate = builder.actualReturnDate;
        this.dailyRateApplied = builder.dailyRateApplied;
        this.plannedDays = builder.plannedDays;
        this.estimatedTotal = builder.estimatedTotal;
        this.lateFeeApplied = builder.lateFeeApplied != null ? builder.lateFeeApplied : BigDecimal.ZERO;
        this.finalTotal = builder.finalTotal;
        this.vehicleStatusAtStart = builder.vehicleStatusAtStart != null
                ? builder.vehicleStatusAtStart
                : VehicleStatus.AVAILABLE;
        this.vehicleStatusAtReturn = builder.vehicleStatusAtReturn;
        this.status = builder.status != null ? builder.status : RentalStatus.ACTIVE;
        this.notes = builder.notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.lateFeeApplied == null) {
            this.lateFeeApplied = BigDecimal.ZERO;
        }
        if (this.vehicleStatusAtStart == null) {
            this.vehicleStatusAtStart = VehicleStatus.AVAILABLE;
        }
        if (this.status == null) {
            this.status = RentalStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRentalCode() {
        return rentalCode;
    }

    public void setRentalCode(String rentalCode) {
        this.rentalCode = rentalCode;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Employee getReturnEmployee() {
        return returnEmployee;
    }

    public void setReturnEmployee(Employee returnEmployee) {
        this.returnEmployee = returnEmployee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpectedEndDate() {
        return expectedEndDate;
    }

    public void setExpectedEndDate(LocalDate expectedEndDate) {
        this.expectedEndDate = expectedEndDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public BigDecimal getDailyRateApplied() {
        return dailyRateApplied;
    }

    public void setDailyRateApplied(BigDecimal dailyRateApplied) {
        this.dailyRateApplied = dailyRateApplied;
    }

    public Integer getPlannedDays() {
        return plannedDays;
    }

    public void setPlannedDays(Integer plannedDays) {
        this.plannedDays = plannedDays;
    }

    public BigDecimal getEstimatedTotal() {
        return estimatedTotal;
    }

    public void setEstimatedTotal(BigDecimal estimatedTotal) {
        this.estimatedTotal = estimatedTotal;
    }

    public BigDecimal getLateFeeApplied() {
        return lateFeeApplied;
    }

    public void setLateFeeApplied(BigDecimal lateFeeApplied) {
        this.lateFeeApplied = lateFeeApplied;
    }

    public BigDecimal getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(BigDecimal finalTotal) {
        this.finalTotal = finalTotal;
    }

    public VehicleStatus getVehicleStatusAtStart() {
        return vehicleStatusAtStart;
    }

    public void setVehicleStatusAtStart(VehicleStatus vehicleStatusAtStart) {
        this.vehicleStatusAtStart = vehicleStatusAtStart;
    }

    public VehicleStatus getVehicleStatusAtReturn() {
        return vehicleStatusAtReturn;
    }

    public void setVehicleStatusAtReturn(VehicleStatus vehicleStatusAtReturn) {
        this.vehicleStatusAtReturn = vehicleStatusAtReturn;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public static final class Builder {
        private Long id;
        private String rentalCode;
        private Customer customer;
        private Vehicle vehicle;
        private Employee employee;
        private Employee returnEmployee;
        private LocalDate startDate;
        private LocalDate expectedEndDate;
        private LocalDate actualReturnDate;
        private BigDecimal dailyRateApplied;
        private Integer plannedDays;
        private BigDecimal estimatedTotal;
        private BigDecimal lateFeeApplied = BigDecimal.ZERO;
        private BigDecimal finalTotal;
        private VehicleStatus vehicleStatusAtStart = VehicleStatus.AVAILABLE;
        private VehicleStatus vehicleStatusAtReturn;
        private RentalStatus status = RentalStatus.ACTIVE;
        private String notes;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder rentalCode(String rentalCode) {
            this.rentalCode = rentalCode;
            return this;
        }

        public Builder customer(Customer customer) {
            this.customer = customer;
            return this;
        }

        public Builder vehicle(Vehicle vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        public Builder employee(Employee employee) {
            this.employee = employee;
            return this;
        }

        public Builder returnEmployee(Employee returnEmployee) {
            this.returnEmployee = returnEmployee;
            return this;
        }

        public Builder startDate(LocalDate startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder expectedEndDate(LocalDate expectedEndDate) {
            this.expectedEndDate = expectedEndDate;
            return this;
        }

        public Builder actualReturnDate(LocalDate actualReturnDate) {
            this.actualReturnDate = actualReturnDate;
            return this;
        }

        public Builder dailyRateApplied(BigDecimal dailyRateApplied) {
            this.dailyRateApplied = dailyRateApplied;
            return this;
        }

        public Builder plannedDays(Integer plannedDays) {
            this.plannedDays = plannedDays;
            return this;
        }

        public Builder estimatedTotal(BigDecimal estimatedTotal) {
            this.estimatedTotal = estimatedTotal;
            return this;
        }

        public Builder lateFeeApplied(BigDecimal lateFeeApplied) {
            this.lateFeeApplied = lateFeeApplied;
            return this;
        }

        public Builder finalTotal(BigDecimal finalTotal) {
            this.finalTotal = finalTotal;
            return this;
        }

        public Builder vehicleStatusAtStart(VehicleStatus vehicleStatusAtStart) {
            this.vehicleStatusAtStart = vehicleStatusAtStart;
            return this;
        }

        public Builder vehicleStatusAtReturn(VehicleStatus vehicleStatusAtReturn) {
            this.vehicleStatusAtReturn = vehicleStatusAtReturn;
            return this;
        }

        public Builder status(RentalStatus status) {
            this.status = status;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Rental build() {
            return new Rental(this);
        }
    }
}

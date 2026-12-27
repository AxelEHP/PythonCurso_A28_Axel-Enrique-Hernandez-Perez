package com.vehiclerental.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.rental.TariffBreakdown;
import com.vehiclerental.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TariffCalculatorServiceTest {

    private TariffCalculatorService tariffCalculatorService;

    @BeforeEach
    void setUp() {
        AppRentalProperties properties = new AppRentalProperties();
        properties.getRental().setMinDays(1);
        properties.getRental().setLateFeeMultiplier(new BigDecimal("1.5"));

        List<TariffCalculationStrategy> strategies = List.of(
                new StandardTariffStrategy(properties),
                new LateReturnTariffStrategy(properties)
        );
        tariffCalculatorService = new TariffCalculatorService(strategies, properties);
    }

    @Test
    void calculateEstimated_shouldMultiplyPlannedDaysByDailyRate() {
        TariffBreakdown result = tariffCalculatorService.calculateEstimated(
                new BigDecimal("1050.00"),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(4, result.billedDays());
        assertEquals(0L, result.overdueDays());
        assertEquals(new BigDecimal("4200.00"), result.baseAmount());
        assertEquals(new BigDecimal("0.00"), result.lateFeeAmount());
        assertEquals(new BigDecimal("4200.00"), result.totalAmount());
    }

    @Test
    void calculateEstimated_shouldChargeMinimumOneDay_whenSameDayRental() {
        TariffBreakdown result = tariffCalculatorService.calculateEstimated(
                new BigDecimal("650.00"),
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 10)
        );

        assertEquals(1, result.billedDays());
        assertEquals(new BigDecimal("650.00"), result.totalAmount());
    }

    @Test
    void calculateFinal_shouldUseStandardStrategy_whenReturnedOnOrBeforeExpectedEndDate() {
        TariffBreakdown onTime = tariffCalculatorService.calculateFinal(
                new BigDecimal("650.00"),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 4),
                LocalDate.of(2026, 12, 4)
        );

        assertEquals(3, onTime.billedDays());
        assertEquals(0L, onTime.overdueDays());
        assertEquals(new BigDecimal("0.00"), onTime.lateFeeAmount());
        assertEquals(new BigDecimal("1950.00"), onTime.totalAmount());

        TariffBreakdown early = tariffCalculatorService.calculateFinal(
                new BigDecimal("650.00"),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 4),
                LocalDate.of(2026, 12, 3)
        );

        assertEquals(2, early.billedDays());
        assertEquals(0L, early.overdueDays());
        assertEquals(new BigDecimal("1300.00"), early.totalAmount());
    }

    @Test
    void calculateFinal_shouldUseLateReturnStrategyWithSurcharge_whenReturnedAfterExpectedEndDate() {
        TariffBreakdown late = tariffCalculatorService.calculateFinal(
                new BigDecimal("1450.00"),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3),
                LocalDate.of(2026, 12, 4)
        );

        assertEquals(3, late.billedDays());
        assertEquals(1L, late.overdueDays());
        assertEquals(new BigDecimal("2900.00"), late.baseAmount());
        assertEquals(new BigDecimal("2175.00"), late.lateFeeAmount());
        assertEquals(new BigDecimal("5075.00"), late.totalAmount());
    }

    @Test
    void calculateFinal_shouldThrowBusinessRuleException_whenReturnDateIsBeforeStartDate() {
        assertThrows(BusinessRuleException.class, () -> tariffCalculatorService.calculateFinal(
                new BigDecimal("950.00"),
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 12),
                LocalDate.of(2026, 12, 9)
        ));
    }

    @Test
    void calculateEstimated_shouldThrowBusinessRuleException_whenExpectedEndBeforeStartOrInvalidRate() {
        assertThrows(BusinessRuleException.class, () -> tariffCalculatorService.calculateEstimated(
                new BigDecimal("950.00"),
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 9)
        ));

        assertThrows(BusinessRuleException.class, () -> tariffCalculatorService.calculateEstimated(
                BigDecimal.ZERO,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 11)
        ));
    }
}

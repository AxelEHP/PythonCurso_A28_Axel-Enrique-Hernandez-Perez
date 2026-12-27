package com.vehiclerental.strategy;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.rental.TariffBreakdown;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/**
 * Estrategia con recargo por mora cuando la devolucion supera la fecha pactada.
 */
@Component
public class LateReturnTariffStrategy implements TariffCalculationStrategy {

    private final int minDays;
    private final BigDecimal lateFeeMultiplier;

    public LateReturnTariffStrategy(AppRentalProperties properties) {
        this.minDays = Math.max(1, properties.getRental().getMinDays());
        this.lateFeeMultiplier = properties.getRental().getLateFeeMultiplier();
    }

    @Override
    public boolean supports(LocalDate expectedEndDate, LocalDate actualReturnDate) {
        return actualReturnDate.isAfter(expectedEndDate);
    }

    @Override
    public TariffBreakdown calculateFinalCharge(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualReturnDate
    ) {
        long rawPlannedDays = ChronoUnit.DAYS.between(startDate, expectedEndDate);
        int baseDays = (int) Math.max(minDays, rawPlannedDays);
        long overdueDays = ChronoUnit.DAYS.between(expectedEndDate, actualReturnDate);

        BigDecimal normalizedRate = dailyRate.setScale(2, RoundingMode.HALF_UP);
        BigDecimal baseAmount = normalizedRate.multiply(BigDecimal.valueOf(baseDays))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal lateFee = normalizedRate
                .multiply(BigDecimal.valueOf(overdueDays))
                .multiply(lateFeeMultiplier)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = baseAmount.add(lateFee).setScale(2, RoundingMode.HALF_UP);

        return new TariffBreakdown(
                baseDays + (int) overdueDays,
                overdueDays,
                normalizedRate,
                baseAmount,
                lateFee,
                totalAmount
        );
    }
}

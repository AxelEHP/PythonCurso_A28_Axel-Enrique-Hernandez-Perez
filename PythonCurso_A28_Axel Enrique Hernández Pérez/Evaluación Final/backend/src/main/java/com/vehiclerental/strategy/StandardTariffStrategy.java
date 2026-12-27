package com.vehiclerental.strategy;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.rental.TariffBreakdown;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/**
 * Estrategia estandar aplicada cuando la devolucion ocurre en o antes de la fecha pactada.
 */
@Component
public class StandardTariffStrategy implements TariffCalculationStrategy {

    private final int minDays;

    public StandardTariffStrategy(AppRentalProperties properties) {
        this.minDays = Math.max(1, properties.getRental().getMinDays());
    }

    @Override
    public boolean supports(LocalDate expectedEndDate, LocalDate actualReturnDate) {
        return !actualReturnDate.isAfter(expectedEndDate);
    }

    @Override
    public TariffBreakdown calculateFinalCharge(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualReturnDate
    ) {
        long rawDays = ChronoUnit.DAYS.between(startDate, actualReturnDate);
        int billedDays = (int) Math.max(minDays, rawDays);
        BigDecimal baseAmount = dailyRate.multiply(BigDecimal.valueOf(billedDays))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new TariffBreakdown(
                billedDays,
                0L,
                dailyRate.setScale(2, RoundingMode.HALF_UP),
                baseAmount,
                zero,
                baseAmount
        );
    }
}

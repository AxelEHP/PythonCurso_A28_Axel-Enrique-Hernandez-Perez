package com.vehiclerental.strategy;

import com.vehiclerental.dto.rental.TariffBreakdown;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato del patron Strategy para calcular tarifas finales de renta en la devolucion.
 */
public interface TariffCalculationStrategy {

    boolean supports(LocalDate expectedEndDate, LocalDate actualReturnDate);

    TariffBreakdown calculateFinalCharge(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualReturnDate
    );
}

package com.vehiclerental.strategy;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.rental.TariffBreakdown;
import com.vehiclerental.exception.BusinessRuleException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Contexto del patron Strategy encargado de seleccionar y ejecutar el calculo de tarifa adecuado.
 */
@Service
public class TariffCalculatorService {

    private final List<TariffCalculationStrategy> strategies;
    private final int minDays;

    public TariffCalculatorService(
            List<TariffCalculationStrategy> strategies,
            AppRentalProperties properties
    ) {
        this.strategies = strategies;
        this.minDays = Math.max(1, properties.getRental().getMinDays());
    }

    /**
     * Calcula la tarifa estimada al momento de registrar una renta.
     */
    public TariffBreakdown calculateEstimated(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate
    ) {
        validateRateAndBaseDates(dailyRate, startDate, expectedEndDate);

        long rawDays = ChronoUnit.DAYS.between(startDate, expectedEndDate);
        int plannedDays = (int) Math.max(minDays, rawDays);
        BigDecimal normalizedRate = dailyRate.setScale(2, RoundingMode.HALF_UP);
        BigDecimal estimatedTotal = normalizedRate.multiply(BigDecimal.valueOf(plannedDays))
                .setScale(2, RoundingMode.HALF_UP);

        return new TariffBreakdown(
                plannedDays,
                0L,
                normalizedRate,
                estimatedTotal,
                BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                estimatedTotal
        );
    }

    /**
     * Calcula la tarifa definitiva en el momento de procesar la devolucion del vehiculo.
     */
    public TariffBreakdown calculateFinal(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualReturnDate
    ) {
        validateRateAndBaseDates(dailyRate, startDate, expectedEndDate);
        if (actualReturnDate == null) {
            throw new BusinessRuleException("La fecha real de devolucion es obligatoria.");
        }
        if (actualReturnDate.isBefore(startDate)) {
            throw new BusinessRuleException("La fecha real de devolucion no puede ser anterior a la fecha de inicio.");
        }

        return strategies.stream()
                .filter(strategy -> strategy.supports(expectedEndDate, actualReturnDate))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException(
                        "No se encontro una estrategia de calculo de tarifa aplicable."
                ))
                .calculateFinalCharge(dailyRate, startDate, expectedEndDate, actualReturnDate);
    }

    private void validateRateAndBaseDates(
            BigDecimal dailyRate,
            LocalDate startDate,
            LocalDate expectedEndDate
    ) {
        if (dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("La tarifa diaria debe ser mayor a cero.");
        }
        if (startDate == null || expectedEndDate == null) {
            throw new BusinessRuleException("Las fechas de inicio y fin esperado son obligatorias.");
        }
        if (expectedEndDate.isBefore(startDate)) {
            throw new BusinessRuleException("La fecha esperada de devolucion no puede ser anterior a la fecha de inicio.");
        }
    }
}

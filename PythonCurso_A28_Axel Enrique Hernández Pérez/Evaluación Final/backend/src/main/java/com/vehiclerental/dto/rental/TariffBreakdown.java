package com.vehiclerental.dto.rental;

import java.math.BigDecimal;

/**
 * Desglose del calculo de tarifa diaria, dias facturados y recargos por mora.
 */
public record TariffBreakdown(
        int billedDays,
        long overdueDays,
        BigDecimal dailyRate,
        BigDecimal baseAmount,
        BigDecimal lateFeeAmount,
        BigDecimal totalAmount
) {
}

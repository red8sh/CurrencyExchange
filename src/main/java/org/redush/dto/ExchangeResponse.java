package org.redush.dto;

import org.redush.model.Currency;

import java.math.BigDecimal;

public record ExchangeResponse(Currency baseCurrency, Currency targetCurrency, BigDecimal rate, BigDecimal amount, BigDecimal convertedAmount) {
}

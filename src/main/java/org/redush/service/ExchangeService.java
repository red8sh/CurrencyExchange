package org.redush.service;

import lombok.RequiredArgsConstructor;
import org.redush.dao.CurrencyDAO;
import org.redush.dao.ExchangeRateDAO;
import org.redush.dto.ExchangeResponse;
import org.redush.exception.NotFoundException;
import org.redush.model.Currency;
import org.redush.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@RequiredArgsConstructor
public class ExchangeService {

    private final ExchangeRateDAO exchangeRateDAO;
    private final CurrencyDAO currencyDAO;

    public ExchangeResponse exchange(String from, String to, String rawAmount) {
        Currency fromCurrency = currencyDAO.findByCode(from).orElseThrow(() -> new NotFoundException("Валюта не найдена"));
        Currency toCurrency = currencyDAO.findByCode(to).orElseThrow(() -> new NotFoundException("Валюта не найдена"));
        BigDecimal amount = new BigDecimal(rawAmount);

        Optional<ExchangeRate> directRate = exchangeRateDAO.findByCodes(from, to);
        if (directRate.isPresent()) {
            ExchangeRate exchangeRate = directRate.get();

            return new ExchangeResponse(
                    fromCurrency,
                    toCurrency,
                    exchangeRate.rate(),
                    amount,
                    calculate(amount, exchangeRate.rate())
            );
        }

        Optional<ExchangeRate> reverseRate = exchangeRateDAO.findByCodes(to, from);
        if (reverseRate.isPresent()) {
            ExchangeRate exchangeRate = reverseRate.get();
            BigDecimal reversed = reverse(exchangeRate.rate());


            return new ExchangeResponse(
                    fromCurrency,
                    toCurrency,
                    exchangeRate.rate(),
                    amount,
                    reversed
            );
        }

        BigDecimal[] arr = exchangeRateDAO.findCrossRatesBySharedBase(fromCurrency.id(), toCurrency.id());

        if (arr == null) {
            throw new NotFoundException("Валюта не найдена");
        }

        return new ExchangeResponse(fromCurrency, toCurrency, calculateCrossRate(arr), amount, calculate(calculateCrossRate(arr), amount));

    }

    private BigDecimal calculateCrossRate(BigDecimal[] arr) {
        return arr[0]
                .divide(arr[1], 6, RoundingMode.HALF_UP);
    }

    private BigDecimal reverse(BigDecimal rate) {
        return BigDecimal.ONE.divide(rate, 6, RoundingMode.HALF_UP);
    }

    private BigDecimal calculate(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }


}

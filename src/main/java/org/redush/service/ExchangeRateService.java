package org.redush.service;

import lombok.RequiredArgsConstructor;
import org.redush.dao.CurrencyDAO;
import org.redush.dao.ExchangeRateDAO;
import org.redush.exception.AlreadyExistsException;
import org.redush.exception.NotFoundException;
import org.redush.model.Currency;
import org.redush.model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class ExchangeRateService {
    private final ExchangeRateDAO exchangeRateDAO;
    private final CurrencyDAO currencyDAO;

    public List<ExchangeRate> findAll() {
        return exchangeRateDAO.findAll();
    }

    public ExchangeRate findByCodes(String baseCode, String targetCode) {
        return exchangeRateDAO.findByCodes(baseCode, targetCode).orElseThrow(() -> new NotFoundException("Обменный курс для пары не найден"));
    }

    public ExchangeRate save(String baseCode, String targetCode, BigDecimal rate) {

        Currency baseCurrency = currencyDAO.findByCode(baseCode)
                .orElseThrow(() ->
                        new NotFoundException("Одна (или обе) валюта из валютной пары не существует в БД")
                );

        Currency targetCurrency = currencyDAO.findByCode(targetCode)
                .orElseThrow(() ->
                        new NotFoundException("Одна (или обе) валюта из валютной пары не существует в БД")
                );

        if (exchangeRateDAO.findByCodes(baseCode, targetCode).isPresent()) {
            throw new AlreadyExistsException("Валютная пара с таким кодом уже существует");
        }

        ExchangeRate exchangeRate = new ExchangeRate(0, baseCurrency, targetCurrency, rate);

        return exchangeRateDAO.save(exchangeRate);
    }

    public ExchangeRate update(String baseCode, String targetCode, BigDecimal rate) {
        ExchangeRate exchangeRate = exchangeRateDAO.findByCodes(baseCode, targetCode).orElseThrow(() ->
                new NotFoundException("Валютная пара отсутствует в базе данных")
        );

        ExchangeRate updated = new ExchangeRate(
                exchangeRate.id(),
                exchangeRate.baseCurrency(),
                exchangeRate.targetCurrency(),
                rate
        );

        return exchangeRateDAO.update(updated);
    }
}

package org.redush.service;

import lombok.RequiredArgsConstructor;
import org.redush.dao.CurrencyDAO;
import org.redush.dto.CurrencyDto;
import org.redush.exception.AlreadyExistsException;
import org.redush.exception.NotFoundException;
import org.redush.model.Currency;
import org.redush.util.mapper.CurrencyMapper;

import java.util.List;

@RequiredArgsConstructor
public class CurrencyService {


    private final CurrencyDAO currencyDAO;
    private final CurrencyMapper currencyMapper;

    public List<CurrencyDto> findAll() {
        return currencyMapper.toDtoList(currencyDAO.findAll());
    }

    public CurrencyDto findByCode(String code) {
        Currency currency = currencyDAO.findByCode(code).orElseThrow(() -> new NotFoundException("Валюта не найдена"));

        return currencyMapper.toDto(currency);
    }

    public Currency save(CurrencyDto currencyDto) {
        if (!currencyDAO.findByCode(currencyDto.fullName()).isEmpty()) {
            throw new AlreadyExistsException("Валюта с таким кодом уже существует");
        }

        Currency currency = currencyMapper.toModel(currencyDto);

        return currencyDAO.save(currency);

    }
}

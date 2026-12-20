package org.redush.util.mapper;

import org.mapstruct.Mapper;
import org.redush.dto.CurrencyDto;
import org.redush.model.Currency;

import java.util.List;

@Mapper
public interface CurrencyMapper {
    CurrencyDto toDto(Currency currency);

    Currency toModel(CurrencyDto currencyDto);

    List<CurrencyDto> toDtoList(List<Currency> currencies);
}

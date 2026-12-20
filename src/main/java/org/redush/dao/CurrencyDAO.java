package org.redush.dao;

import lombok.RequiredArgsConstructor;
import org.redush.exception.DatabaseException;
import org.redush.model.Currency;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class CurrencyDAO {

    private static final String SELECT_ALL_CURRENCIES_QUERY =
            "SELECT id, full_name, code, sign FROM currencies";

    private static final String SELECT_BY_CODE_QUERY =
            "SELECT id, full_name, code, sign FROM currencies where code = ?";

    private static final String INSERT_INTO_CURRENCIES_QUERY =
            "INSERT INTO currencies (full_name, code, sign) VALUES (?, ?, ?)";


    private static final String DB_ERROR_MASSAGE = "База данных недоступна";

    private final Connection connection;

    public List<Currency> findAll() {
        List<Currency> currencies = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(SELECT_ALL_CURRENCIES_QUERY);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Currency currency = new Currency(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("code"),
                        rs.getString("sign")
                );

                currencies.add(currency);
            }

        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }

        return currencies;
    }

    public Optional<Currency> findByCode(String code) {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_BY_CODE_QUERY)) {
            ps.setString(1, code);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new Currency(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("code"),
                        rs.getString("sign")
                ));
            }

        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }
    }

    public Currency save(Currency currency) {
        try (PreparedStatement ps = connection.prepareStatement(INSERT_INTO_CURRENCIES_QUERY, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, currency.fullName());
            ps.setString(2, currency.code());
            ps.setString(3, currency.sign());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();

                return new Currency(
                        rs.getInt(1),
                        currency.fullName(),
                        currency.code(),
                        currency.sign()
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }
    }
}

package org.redush.dao;

import lombok.RequiredArgsConstructor;
import org.redush.exception.DatabaseException;
import org.redush.model.Currency;
import org.redush.model.ExchangeRate;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class ExchangeRateDAO {

    private static final String SELECT_ALL_EXCHANGE_RATES_QUERY = """
               SELECT 
            
               er.id id,
            
               bc.id base_id,
               bc.full_name base_full_name,
               bc.code base_code,
               bc.sign base_sign,
            
               tc.id target_id,
               tc.full_name target_full_name,
               tc.code target_code,
               tc.sign target_sign,
            
               er.rate rate
            
               FROM exchange_rates er
               JOIN currencies bc ON er.base_id = bc.id
               JOIN currencies tc ON er.target_id = tc.id;
            """;

    private static final String SELECT_EXCHANGE_RATE_BY_CODES_QUERY = """
            SELECT
            
            er.id id,
            bc.id base_id,
            bc.full_name base_full_name,
            bc.code base_code,
            bc.sign base_sign,
            
            tc.id target_id,
            tc.full_name target_full_name,
            tc.code target_code,
            tc.sign target_sign,
            
            er.rate rate
            
            FROM exchange_rates er
            JOIN currencies bc ON er.base_id = bc.id
            JOIN currencies tc ON er.target_id = tc.id
            
            WHERE bc.code = ?
            AND tc.code = ?
            
            """;

    private static final String INSERT_INTO_EXCHANGE_RATE_QUERY = """
            INSERT INTO exchange_rates (base_id, target_id, rate) VALUES (?, ?, ?);
            """;

    private static final String UPDATE_EXCHANGE_RATES_QUERY = """
            UPDATE exchange_rates SET rate = ? WHERE id = ?;
            """;

    private static final String FIND_CROSS_RATE_BY_SHARED_BASE_QUERY = """
                SELECT
                er1.rate rate_from,
                er2.rate rate_to
                FROM exchange_rates er1
                JOIN exchange_rates er2
                    ON er1.base_id = er2.base_id
                WHERE er1.target_id = ?
                    AND er2.target_id = ?
                """;

    private static final String DB_ERROR_MASSAGE = "База данных недоступна";

    private final Connection connection;

    public List<ExchangeRate> findAll() {
        List<ExchangeRate> exchangeRates = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(SELECT_ALL_EXCHANGE_RATES_QUERY); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Currency base = mapCurrency(rs, "base");
                Currency target = mapCurrency(rs, "target");

                exchangeRates.add(new ExchangeRate(rs.getInt("id"), base, target, rs.getBigDecimal("rate")));
            }

        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }

        return exchangeRates;
    }

    private Currency mapCurrency(ResultSet rs, String prefix) throws SQLException {
        return new Currency(rs.getInt(prefix + "_id"), rs.getString(prefix + "_full_name"), rs.getString(prefix + "_code"), rs.getString(prefix + "_sign"));
    }

    public Optional<ExchangeRate> findByCodes(String baseCode, String targetCode) {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_EXCHANGE_RATE_BY_CODES_QUERY)) {
            ps.setString(1, baseCode);
            ps.setString(2, targetCode);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new ExchangeRate(rs.getInt("id"), mapCurrency(rs, "base"), mapCurrency(rs, "target"), rs.getBigDecimal("rate")));
            }
        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }
    }

    public ExchangeRate save(ExchangeRate exchangeRate) {
        try (PreparedStatement ps = connection.prepareStatement(INSERT_INTO_EXCHANGE_RATE_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, exchangeRate.baseCurrency().id());
            ps.setInt(2, exchangeRate.targetCurrency().id());
            ps.setBigDecimal(3, exchangeRate.rate());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();

                return new ExchangeRate(rs.getInt(1), exchangeRate.baseCurrency(), exchangeRate.targetCurrency(), exchangeRate.rate());
            }

        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }
    }

    public ExchangeRate update(ExchangeRate exchangeRate) {
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_EXCHANGE_RATES_QUERY)) {
            ps.setBigDecimal(1, exchangeRate.rate());
            ps.setInt(2, exchangeRate.id());
            ps.executeUpdate();

            return exchangeRate;

        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }

    }

    public BigDecimal[] findCrossRatesBySharedBase(int from, int to) {
        try(PreparedStatement ps = connection.prepareStatement(FIND_CROSS_RATE_BY_SHARED_BASE_QUERY)) {
            ps.setInt(1, from);
            ps.setInt(2, to);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                BigDecimal rateFrom = rs.getBigDecimal("rate_from");
                BigDecimal rateTo = rs.getBigDecimal("rate_to");

                return new BigDecimal[] {rateFrom, rateTo};
            }
        } catch (SQLException e) {
            throw new DatabaseException(DB_ERROR_MASSAGE);
        }
    }
}

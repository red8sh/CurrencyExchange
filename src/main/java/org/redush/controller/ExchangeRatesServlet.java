package org.redush.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.redush.exception.ValidationException;
import org.redush.model.ExchangeRate;
import org.redush.service.ExchangeRateService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.redush.util.web.ResponseWriter.sendResponse;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {

    private ExchangeRateService exchangeRateService;

    @Override
    public void init() throws ServletException {
        exchangeRateService = (ExchangeRateService) getServletContext().getAttribute(ExchangeRateService.class.getName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRate> exchangeRates = exchangeRateService.findAll();
        sendResponse(resp, exchangeRates, 200);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String baseCode = req.getParameter("baseCurrencyCode");
        String targetCode = req.getParameter("targetCurrencyCode");
        String rawRate = req.getParameter("rate");

        if (baseCode == null || targetCode == null || rawRate == null) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        BigDecimal rate = new BigDecimal(rawRate);

        ExchangeRate exchangeRate = exchangeRateService.save(baseCode, targetCode, rate);
        sendResponse(resp, exchangeRate, 201);
    }
}

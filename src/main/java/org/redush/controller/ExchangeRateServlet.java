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
import java.util.stream.Collectors;

import static org.redush.util.web.ResponseWriter.sendResponse;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {

    private ExchangeRateService exchangeRateService;

    @Override
    public void init() throws ServletException {
        exchangeRateService = (ExchangeRateService) getServletContext().getAttribute(ExchangeRateService.class.getName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.length() == 1) {
            throw new ValidationException("Коды валют пары отсутствуют в адресе");
        }

        String baseCode = pathInfo.substring(1, 4);
        String targetCode = pathInfo.substring(4, 7);

        ExchangeRate exchangeRate = exchangeRateService.findByCodes(baseCode, targetCode);
        sendResponse(resp, exchangeRate, 200);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo().toUpperCase();

        String baseCode = pathInfo.substring(1, 4);
        String targetCode = pathInfo.substring(4, 7);

        String rawString = req.getReader().lines().collect(Collectors.joining());

        if (rawString.isBlank()) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        String[] keyValue = rawString.split("&")[0].split("=");
        BigDecimal rate = new BigDecimal(keyValue[1]);

        ExchangeRate exchangeRate = exchangeRateService.update(baseCode, targetCode, rate);
        sendResponse(resp, exchangeRate, 200);
    }
}

package org.redush.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.redush.dto.CurrencyDto;
import org.redush.exception.ValidationException;
import org.redush.model.Currency;
import org.redush.service.CurrencyService;

import java.io.IOException;
import java.util.List;

import static org.redush.util.web.ResponseWriter.sendResponse;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {

    private CurrencyService currencyService;

    @Override
    public void init() throws ServletException {
        currencyService = (CurrencyService) getServletContext().getAttribute(CurrencyService.class.getName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<CurrencyDto> currencies = currencyService.findAll();
        sendResponse(resp, currencies, 200);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String name = req.getParameter("name");
        String code = req.getParameter("code");
        String sign = req.getParameter("sign");

        if (name == null || code == null || sign == null) {
            throw new ValidationException("Отсутствует нужное поле формы");
        }

        System.out.println("bye");

        CurrencyDto currencyDto = new CurrencyDto(name, code, sign);

        Currency currency = currencyService.save(currencyDto);

        sendResponse(resp, currency, 201);
    }
}

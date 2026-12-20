package org.redush.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.redush.dto.CurrencyDto;
import org.redush.exception.ValidationException;
import org.redush.service.CurrencyService;

import java.io.IOException;

import static org.redush.util.web.ResponseWriter.sendResponse;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {
    private CurrencyService currencyService;

    @Override
    public void init() throws ServletException {
        currencyService = (CurrencyService) getServletContext().getAttribute(CurrencyService.class.getName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo.length() == 1) {
            throw new ValidationException("Код валюты отсутствует в адресе");
        }

        String code = pathInfo.substring(1).toUpperCase();

        CurrencyDto currencyDto = currencyService.findByCode(code);

        sendResponse(resp, currencyDto, 200);
    }
}

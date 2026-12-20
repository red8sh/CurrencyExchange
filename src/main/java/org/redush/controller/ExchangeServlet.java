package org.redush.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.redush.dto.ExchangeResponse;
import org.redush.service.ExchangeService;
import org.redush.util.web.ResponseWriter;

import java.io.IOException;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    private ExchangeService exchangeService;

    @Override
    public void init() throws ServletException {
        exchangeService = (ExchangeService) getServletContext().getAttribute(ExchangeService.class.getName());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String amount = req.getParameter("amount");

        ExchangeResponse exchangeResponse = exchangeService.exchange(from, to, amount);

        ResponseWriter.sendResponse(resp, exchangeResponse, 200);
    }
}

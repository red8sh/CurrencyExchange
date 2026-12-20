package org.redush.util.context;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mapstruct.factory.Mappers;
import org.redush.dao.CurrencyDAO;
import org.redush.dao.ExchangeRateDAO;
import org.redush.service.CurrencyService;
import org.redush.service.ExchangeRateService;
import org.redush.service.ExchangeService;
import org.redush.util.db.ConnectionManager;
import org.redush.util.mapper.CurrencyMapper;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        CurrencyMapper currencyMapper = Mappers.getMapper(CurrencyMapper.class);

        CurrencyDAO currencyDAO = new CurrencyDAO(ConnectionManager.getConnection());
        CurrencyService currencyService = new CurrencyService(currencyDAO, currencyMapper);
        context.setAttribute(CurrencyService.class.getName(), currencyService);

        ExchangeRateDAO exchangeRateDAO = new ExchangeRateDAO(ConnectionManager.getConnection());
        ExchangeRateService exchangeRateService = new ExchangeRateService(exchangeRateDAO, currencyDAO);
        context.setAttribute(ExchangeRateService.class.getName(), exchangeRateService);

        ExchangeService exchangeService = new ExchangeService(exchangeRateDAO, currencyDAO);
        context.setAttribute(ExchangeService.class.getName(), exchangeService);


    }
}

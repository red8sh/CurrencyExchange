package org.redush.util;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.redush.exception.AlreadyExistsException;
import org.redush.exception.DatabaseException;
import org.redush.exception.NotFoundException;
import org.redush.exception.ValidationException;

import java.io.IOException;

import static org.redush.util.web.ResponseWriter.sendError;

@WebFilter("/*")
public class ExceptionHandlerFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } catch (AlreadyExistsException e) {
            sendError(response,  e.getMessage(), 409);
        } catch (NotFoundException e) {
            sendError(response, e.getMessage(), 404 );
        } catch (ValidationException e) {
            sendError(response,  e.getMessage(), 400);
        } catch (DatabaseException e) {
            sendError(response,  e.getMessage(), 500);
        }
    }
}

package org.redush.util.web;

import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;
import org.redush.dto.ErrorResponse;

import java.io.IOException;

@UtilityClass
public class ResponseWriter {

    public static void sendResponse(HttpServletResponse response, Object body, int status) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.getWriter().write(JsonUtil.toJson(body));
    }

    public static void sendError(HttpServletResponse response, String message, int status) throws IOException {
        sendResponse(response, new ErrorResponse(message), status);
    }
}

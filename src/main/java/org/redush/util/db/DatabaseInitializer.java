package org.redush.util.db;


import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

@WebListener
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Connection connection = ConnectionManager.getConnection();

        try (
                InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql");
                BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is), StandardCharsets.UTF_8));
                Statement statement = connection.createStatement()
        ) {
            StringBuilder sql = new StringBuilder();
            String line = reader.readLine();

            while (line != null) {
                sql.append(line);
                line = reader.readLine();
            }

            for (String query : sql.toString().split(";")) {
                if (!query.isBlank()) {
                    statement.execute(query);
                }
            }


        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

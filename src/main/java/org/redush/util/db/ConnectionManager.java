package org.redush.util.db;

import lombok.Getter;
import lombok.experimental.UtilityClass;

import java.io.File;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@UtilityClass
public class ConnectionManager {

    private static final String DB_FILE_NAME = "currency_exchange.db";

    @Getter
    private static final Connection connection;

    static {
        try {
            Class.forName("org.sqlite.JDBC");

            File dbFile = resolveDbFile();

            System.out.println("DB file path: " + dbFile.getAbsolutePath());


            if (dbFile.exists()) {
                dbFile.delete();
            }

            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());

        } catch (ClassNotFoundException | SQLException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private static File resolveDbFile() throws URISyntaxException {
        File classesDir = new File(
                ConnectionManager.class.getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI()
        );
        return new File(classesDir, DB_FILE_NAME);
    }

}
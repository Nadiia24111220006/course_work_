package com.mobilecompany.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHandler {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseHandler.class);
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=MobileCompanyDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "Admin123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            logger.error("Критичний збій бази даних! Відправка сповіщення...");

            EmailUtil.sendCriticalError(e.getMessage());

            throw new SQLException("Помилка БД", e);
        }
    }
}

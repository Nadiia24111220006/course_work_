package com.mobilecompany.util;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void testGetConnection() {
        assertDoesNotThrow(() -> {
            try (Connection conn = DatabaseHandler.getConnection()) {
                assertNotNull(conn, "З'єднання має бути встановлено");
                assertFalse(conn.isClosed());
            }
        });
    }
}
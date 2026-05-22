package com.mobilecompany.repository;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.util.DatabaseHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class TariffRepositoryTest {

    private TariffRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new TariffRepository();

        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM clients");
            stmt.execute("DELETE FROM tariffs");
        }

        Tariff testTariff = new BaseTariff("T1", "Базовий", 150.0, 500, 100, 5.0, true, false);
        repository.save(testTariff);
    }

    @Test
    void testSaveAndFindById() {
        Tariff found = repository.findById("T1");
        assertNotNull(found);
        assertEquals("Базовий", found.getName());
    }

    @Test
    void testFindAll() {
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDelete() {
        assertTrue(repository.delete("T1"));
        assertNull(repository.findById("T1"));
    }
    @Test
    void testUpdateTariff() {
        Tariff t = new BaseTariff("UPDATE-ID", "Old Name", 100.0, 0, 0, 0, false, false);
        repository.save(t);

        boolean result = repository.update("UPDATE-ID", "New Super Name", 199.99, 500, 20.5, 50);

        assertTrue(result);
        Tariff updated = repository.findById("UPDATE-ID");
        assertEquals("New Super Name", updated.getName());
        assertEquals(199.99, updated.getMonthlyPrice());

        repository.delete("UPDATE-ID");
    }
}
package com.mobilecompany.repository;

import com.mobilecompany.model.BaseTariff;
import com.mobilecompany.model.Client;
import com.mobilecompany.model.Tariff;
import com.mobilecompany.util.DatabaseHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class ClientRepositoryTest {

    private ClientRepository clientRepository;
    private TariffRepository tariffRepository;
    private Client testClient;

    @BeforeEach
    void setUp() throws Exception {
        tariffRepository = new TariffRepository();
        clientRepository = new ClientRepository(tariffRepository);

        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM clients");
            stmt.execute("DELETE FROM tariffs");
        }

        Tariff tariff = new BaseTariff("TA", "Тариф A", 100.0, 0, 0, 0, false, false);
        tariffRepository.save(tariff);

        testClient = new Client("Іван", "0501112233", "ivan@example.com", tariff);
        clientRepository.save(testClient);
    }

    @Test
    void testSaveAndFindAll() {
        assertEquals(1, clientRepository.findAll().size());
        Client found = clientRepository.findAll().get(0);
        assertEquals("Іван", found.getName());
    }

    @Test
    void testDelete() {
        assertTrue(clientRepository.delete(testClient.getId()));
        assertEquals(0, clientRepository.findAll().size());
    }
}
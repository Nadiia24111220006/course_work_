package com.mobilecompany.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void testClientCreationWithAndWithoutTariff() {
        BaseTariff tariff = new BaseTariff("TA", "Тариф А", 100.0, 0, 0, 0, false, false);

        Client clientWithTariff = new Client("Іван", "0501112233", "ivan@example.com", tariff);
        assertEquals(1, tariff.getClientCount());

        Client clientWithoutTariff = new Client("Петро", "0509998877", "petro@example.com", null);
        assertNull(clientWithoutTariff.getTariff());
    }

    @Test
    void testChangeTariffFlow() {
        BaseTariff tOld = new BaseTariff("TO", "Old", 1.0, 0, 0, 0, false, false);
        BaseTariff tNew = new BaseTariff("TN", "New", 2.0, 0, 0, 0, false, false);

        Client client = new Client("Tester", "123", "t@t.com", tOld);

        client.changeTariff(tNew);
        assertEquals(0, tOld.getClientCount());
        assertEquals(1, tNew.getClientCount());

        client.changeTariff(null);
        assertEquals(0, tNew.getClientCount());
        assertNull(client.getTariff());
    }
}
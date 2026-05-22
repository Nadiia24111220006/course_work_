package com.mobilecompany.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TariffTest {

    @Test
    void testClientCountAndRevenueLogic() {
        BaseTariff tariff = new BaseTariff("T_Abs", "Abstract", 50.0, 0, 0, 0, false, false);

        assertEquals(0, tariff.getClientCount());
        assertEquals(0.0, tariff.calculateMonthlyRevenue());

        tariff.addClient();
        assertEquals(1, tariff.getClientCount());
        assertEquals(50.0, tariff.calculateMonthlyRevenue()); // 1 * 50.0

        tariff.removeClient();
        assertEquals(0, tariff.getClientCount());
        tariff.removeClient();
        assertEquals(0, tariff.getClientCount());
    }

    @Test
    void testSettersAndGettters() {
        BaseTariff tariff = new BaseTariff("T_Set", "Old Name", 10.0, 1, 1, 1.0, false, false);

        tariff.setName("New Name");
        tariff.setMonthlyPrice(15.5);

        assertEquals("New Name", tariff.getName());
        assertEquals(15.5, tariff.getMonthlyPrice());
        assertTrue(tariff.toString().contains("New Name"));
    }
}
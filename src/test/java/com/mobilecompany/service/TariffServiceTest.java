package com.mobilecompany.service;

import com.mobilecompany.model.Tariff;
import org.junit.jupiter.api.Test;
import com.mobilecompany.model.MobileTariff;
import static org.junit.jupiter.api.Assertions.*;

public class TariffServiceTest {

    @Test
    void testMonthlyRevenueCalculation() {

        Tariff tariff = new MobileTariff("T-001", "Smart Pro", 150.0, 300, 100, 20.0);

        tariff.addClient();
        tariff.addClient();
        tariff.addClient();

        assertEquals(450.0, tariff.calculateMonthlyRevenue(),
                "Розрахунок доходу має бути: ціна * кількість клієнтів");
    }

    @Test
    void testClientLimitSafety() {
        Tariff tariff = new MobileTariff("T-002", "Basic", 50.0, 100, 50, 5.0);


        tariff.removeClient();
        assertEquals(0, tariff.getClientCount(), "Кількість клієнтів не може бути від'ємною");
    }
}
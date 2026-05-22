package com.mobilecompany.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BusinessTariffTest {

    @Test
    void testBusinessTariffProperties() {
        BusinessTariff tariff = new BusinessTariff("T_Bus", "Business", 300.0, 300, 30, 3.0, true, false, true);

        assertTrue(tariff.hasCorporateServices());
        assertFalse(tariff.hasConferenceCalls());
        assertTrue(tariff.hasDedicatedManager());

        assertTrue(tariff.toString().contains("Бізнес"));
    }
}
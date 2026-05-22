package com.mobilecompany.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PremiumTariffTest {

    @Test
    void testPremiumTariffProperties() {
        PremiumTariff tariff = new PremiumTariff("T_Prem", "Premium", 200.0, 200, 20, 2.0, false, true, true);

        assertFalse(tariff.hasInternationalCalls());
        assertTrue(tariff.hasEntertainmentPack());
        assertTrue(tariff.hasPrioritySupport());

        assertTrue(tariff.toString().contains("Преміум"));
    }
}
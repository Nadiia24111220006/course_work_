package com.mobilecompany.service;

import com.mobilecompany.model.Tariff;
import java.util.List;

/**
 * Клас "Мобільна компанія", що відповідає за управління
 * колекцією тарифів та бізнес-логіку.
 */
public class MobileCompany {
    private String companyName;
    private List<Tariff> tariffs;

    public MobileCompany(String companyName, List<Tariff> tariffs) {
        this.companyName = companyName;
        this.tariffs = tariffs;
    }

    /**
     * Обчислює загальну кількість клієнтів,
     * що користуються всіма тарифами компанії.
     */
    public int calculateTotalClients() {
        if (tariffs == null || tariffs.isEmpty()) {
            return 0;
        }

        return tariffs.stream()
                .mapToInt(Tariff::getClientCount)
                .sum();
    }

    public List<Tariff> getTariffs() {
        return tariffs;
    }

    public void setTariffs(List<Tariff> tariffs) {
        this.tariffs = tariffs;
    }

    public String getCompanyName() {
        return companyName;
    }
}
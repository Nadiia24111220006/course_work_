package com.mobilecompany.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Client implements Serializable {
    private final String id;
    private final String name;
    private final String phoneNumber;
    private final String email;
    private final LocalDateTime registrationDate;
    private Tariff tariff;

    public Client(String name, String phoneNumber, String email, Tariff tariff) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.registrationDate = LocalDateTime.now();
        this.tariff = tariff;

        if (tariff != null) {
            tariff.addClient();
        }
    }

    public Client(String id, String name, String phoneNumber, String email, LocalDateTime registrationDate, Tariff tariff) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.registrationDate = registrationDate;
        this.tariff = tariff;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public Tariff getTariff() { return tariff; }

    public void setTariff(Tariff tariff) { this.tariff = tariff; }

    public void changeTariff(Tariff newTariff) {
        if (this.tariff != null) {
            this.tariff.removeClient();
        }

        this.tariff = newTariff;

        if (this.tariff != null) {
            this.tariff.addClient();
        }
    }
}
package com.mobilecompany.model;

import java.io.Serializable;

public class MobileTariff extends Tariff {

    public MobileTariff(String id, String name, double monthlyPrice, int includedMinutes,
                        int includedSms, double includedInternetGB) {

        super(id, name, monthlyPrice, includedMinutes, includedSms, includedInternetGB);
    }
}
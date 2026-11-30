package com.arenakampus.service;

import com.arenakampus.config.AppConstants;

public class SubsidiLokalPolicy implements SubsidiPolicy {

    private final boolean regional;

    public SubsidiLokalPolicy(boolean regional) {
        this.regional = regional;
    }

    @Override
    public double hitungSubsidi(double biayaDaftar) {
        double persen = regional ? AppConstants.PERSEN_SUBSIDI_REGIONAL : AppConstants.PERSEN_SUBSIDI_KAMPUS;
        return Math.round(biayaDaftar * persen);
    }

    @Override
    public String getKeteranganKebijakan() {
        return regional ? "Subsidi Regional (40%)" : "Subsidi Kampus (25%)";
    }
}

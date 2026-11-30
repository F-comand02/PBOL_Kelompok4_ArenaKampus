package com.arenakampus.service;

import com.arenakampus.config.AppConstants;

public class SubsidiNasionalPolicy implements SubsidiPolicy {

    private final boolean internasional;

    public SubsidiNasionalPolicy(boolean internasional) {
        this.internasional = internasional;
    }

    @Override
    public double hitungSubsidi(double biayaDaftar) {
        double persen = internasional
                ? AppConstants.PERSEN_SUBSIDI_INTERNASIONAL
                : AppConstants.PERSEN_SUBSIDI_NASIONAL;
        return Math.round(biayaDaftar * persen);
    }

    @Override
    public String getKeteranganKebijakan() {
        return internasional ? "Subsidi Internasional (80%)" : "Subsidi Nasional (70%)";
    }
}

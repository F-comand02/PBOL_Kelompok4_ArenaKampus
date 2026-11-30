package com.arenakampus.service;

public final class SubsidiPolicyFactory {

    private SubsidiPolicyFactory() {
    }

    public static SubsidiPolicy getPolicy(String tingkatKompetisi) {
        if ("INTERNASIONAL".equalsIgnoreCase(tingkatKompetisi)) {
            return new SubsidiNasionalPolicy(true);
        }
        if ("NASIONAL".equalsIgnoreCase(tingkatKompetisi)) {
            return new SubsidiNasionalPolicy(false);
        }
        if ("REGIONAL".equalsIgnoreCase(tingkatKompetisi)) {
            return new SubsidiLokalPolicy(true);
        }
        return new SubsidiLokalPolicy(false);
    }
}

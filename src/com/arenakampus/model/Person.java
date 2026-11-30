package com.arenakampus.model;

public abstract class Person extends BaseEntity {

    protected String namaLengkap;

    protected Person() {
        super();
    }

    protected Person(int id, String namaLengkap) {
        super(id);
        this.namaLengkap = namaLengkap;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public abstract String getIdentitasUnik();

    public abstract String getPeranAkademik();

    @Override
    public String getRingkasan() {
        return getPeranAkademik() + " - " + namaLengkap + " (" + getIdentitasUnik() + ")";
    }
}

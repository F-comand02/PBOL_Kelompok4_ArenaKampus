package com.arenakampus.model;


public abstract class BaseEntity {

    protected int id;

    protected BaseEntity() {
        this.id = 0;
    }

    protected BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /**
     * Setiap entitas turunan wajib mendefinisikan ringkasan deskriptifnya sendiri.
     */
    public abstract String getRingkasan();
}

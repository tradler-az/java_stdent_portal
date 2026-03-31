package com.chuka.srms.config;

public enum PersistenceMode {
    FILE, DATABASE;

    public static PersistenceMode from(String value) {
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return FILE;
        }
    }
}
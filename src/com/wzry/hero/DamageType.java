package com.wzry.hero;

public enum DamageType {
    MAGIC("法术"),
    PHYSICAL("物理");

    private final String label;

    DamageType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

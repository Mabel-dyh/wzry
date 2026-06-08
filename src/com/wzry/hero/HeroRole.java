package com.wzry.hero;

public enum HeroRole {
    MAGE("法师"),
    MARKSMAN("射手"),
    WARRIOR("战士");

    private final String label;

    HeroRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

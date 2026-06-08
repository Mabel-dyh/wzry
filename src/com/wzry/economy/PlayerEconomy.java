package com.wzry.economy;

public class PlayerEconomy {
    private int gold;

    public void reset() {
        gold = 0;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        if (amount > 0) {
            gold += amount;
        }
    }

    public boolean spend(int amount) {
        if (amount <= 0 || gold < amount) {
            return false;
        }
        gold -= amount;
        return true;
    }
}

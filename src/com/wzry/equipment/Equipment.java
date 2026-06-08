package com.wzry.equipment;

/** 可购买装备，每件仅可购买一次 */
public enum Equipment {
    IRON_SWORD("铁剑", "普攻+40", 400,
            40, 0, 0, 0, 0, false, 0),
    BUSTER("破军", "半血以下+30%伤", 1500,
            0, 0, 0, 0, 0, true, 0.30),
    SPELL_BOOK("法术书", "技能伤害+50%", 700,
            0, 0.50, 0, 0, 0, false, 0),
    COOLDOWN_BOOTS("冷却靴", "技能CD-20%", 400,
            0, 0, 0.20, 0, 0, false, 0),
    OVERLORD("霸者", "物防+600 法防+300", 1000,
            0, 0, 0, 600, 300, false, 0),
    MAGIC_CLOAK("魔女", "法防+500", 600,
            0, 0, 0, 0, 500, false, 0);

    private final String name;
    private final String effectText;
    private final int cost;
    private final double basicDamageBonus;
    private final double skillDamageMultiplier;
    private final double skillCooldownReduceRatio;
    private final double physicalDefenseBonus;
    private final double magicDefenseBonus;
    private final boolean executeBelowHalfHp;
    private final double executeBonusRatio;

    Equipment(String name, String effectText, int cost,
              double basicDamageBonus,
              double skillDamageMultiplier,
              double skillCooldownReduceRatio,
              double physicalDefenseBonus,
              double magicDefenseBonus,
              boolean executeBelowHalfHp,
              double executeBonusRatio) {
        this.name = name;
        this.effectText = effectText;
        this.cost = cost;
        this.basicDamageBonus = basicDamageBonus;
        this.skillDamageMultiplier = skillDamageMultiplier;
        this.skillCooldownReduceRatio = skillCooldownReduceRatio;
        this.physicalDefenseBonus = physicalDefenseBonus;
        this.magicDefenseBonus = magicDefenseBonus;
        this.executeBelowHalfHp = executeBelowHalfHp;
        this.executeBonusRatio = executeBonusRatio;
    }

    public String getName() {
        return name;
    }

    public String getEffectText() {
        return effectText;
    }

    public int getCost() {
        return cost;
    }

    public double getBasicDamageBonus() {
        return basicDamageBonus;
    }

    public double getSkillDamageMultiplier() {
        return skillDamageMultiplier;
    }

    public double getSkillCooldownReduceRatio() {
        return skillCooldownReduceRatio;
    }

    public double getPhysicalDefenseBonus() {
        return physicalDefenseBonus;
    }

    public double getMagicDefenseBonus() {
        return magicDefenseBonus;
    }

    public boolean isExecuteBelowHalfHp() {
        return executeBelowHalfHp;
    }

    public double getExecuteBonusRatio() {
        return executeBonusRatio;
    }
}

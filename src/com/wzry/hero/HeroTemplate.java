package com.wzry.hero;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public enum HeroTemplate {
    CHANG_E("嫦娥", HeroRole.MAGE, DamageType.MAGIC, 900, 45, 50, 240),
    NUWA("女娲", HeroRole.MAGE, DamageType.MAGIC, 950, 50, 55, 230),
    SUN_QUAN("孙权", HeroRole.MARKSMAN, DamageType.PHYSICAL, 750, 25, 110, 140),
    LUBAN("鲁班", HeroRole.MARKSMAN, DamageType.PHYSICAL, 700, 20, 120, 130),
    LU_BU("吕布", HeroRole.WARRIOR, DamageType.PHYSICAL, 1200, 70, 85, 150),
    MA_CHAO("马超", HeroRole.WARRIOR, DamageType.PHYSICAL, 1150, 65, 90, 145);

    private final String displayName;
    private final HeroRole role;
    private final DamageType damageType;
    private final double maxHp;
    private final double defense;
    private final double basicDamage;
    private final double skillDamage;

    HeroTemplate(String displayName, HeroRole role, DamageType damageType,
                 double maxHp, double defense, double basicDamage, double skillDamage) {
        this.displayName = displayName;
        this.role = role;
        this.damageType = damageType;
        this.maxHp = maxHp;
        this.defense = defense;
        this.basicDamage = basicDamage;
        this.skillDamage = skillDamage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public HeroRole getRole() {
        return role;
    }

    public DamageType getDamageType() {
        return damageType;
    }

    public double getMaxHp() {
        return maxHp;
    }

    public double getDefense() {
        return defense;
    }

    public double getBasicDamage() {
        return basicDamage;
    }

    public double getSkillDamage() {
        return skillDamage;
    }

    /** 选英雄/头像贴图文件名（不含扩展名），对应 sprites/ 下拼音命名 */
    public String getPortraitSpriteKey() {
        return switch (this) {
            case CHANG_E -> "change";
            case NUWA -> "nvwa";
            case SUN_QUAN -> "sunquan";
            case LUBAN -> "luban";
            case LU_BU -> "lvbu";
            case MA_CHAO -> "machao";
        };
    }

    public static List<HeroTemplate> byRole(HeroRole role) {
        return Arrays.stream(values()).filter(h -> h.role == role).toList();
    }

    public static HeroTemplate randomEnemy(HeroTemplate exclude) {
        HeroTemplate[] pool = values();
        HeroTemplate pick;
        do {
            pick = pool[ThreadLocalRandom.current().nextInt(pool.length)];
        } while (pick == exclude);
        return pick;
    }
}

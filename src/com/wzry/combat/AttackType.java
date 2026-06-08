package com.wzry.combat;

import java.awt.Color;

/** 各类攻击类型，对应不同伤害与视觉效果 */
public enum AttackType {
    HERO_BASIC(80, 200, new Color(255, 255, 180), 16, false),
    HERO_SKILL(200, 450, new Color(255, 100, 50), 22, true),
    MINION_BASIC(30, 150, new Color(255, 235, 140), 13, false),
    TOWER(60, 350, null, 15, false);

    private final double damage;
    private final long effectDurationMs;
    private final Color effectColor;
    private final int damageFontSize;
    private final boolean skillHit;

    AttackType(double damage, long effectDurationMs, Color effectColor, int damageFontSize, boolean skillHit) {
        this.damage = damage;
        this.effectDurationMs = effectDurationMs;
        this.effectColor = effectColor;
        this.damageFontSize = damageFontSize;
        this.skillHit = skillHit;
    }

    public double getDamage() {
        return damage;
    }

    public long getEffectDurationMs() {
        return effectDurationMs;
    }

    public Color getEffectColor() {
        return effectColor;
    }

    public int getDamageFontSize() {
        return damageFontSize;
    }

    public boolean isSkillHit() {
        return skillHit;
    }

    /** 防御塔光束使用阵营色 */
    public Color colorForTeam(com.wzry.entity.Team team) {
        if (this == TOWER) {
            return team == com.wzry.entity.Team.BLUE
                    ? new Color(100, 160, 255)
                    : new Color(255, 90, 90);
        }
        return effectColor;
    }
}

package com.wzry.combat;

import com.wzry.entity.Entity;
import com.wzry.entity.Hero;
import com.wzry.hero.DamageType;

public final class DefenseCalculator {
    private DefenseCalculator() {}

    /** 物理/法术分别减伤：实际伤害 = 原始伤害 × 100 / (100 + 对应防御) */
    public static double applyDefense(Entity target, double rawDamage, DamageType damageType) {
        if (rawDamage <= 0) {
            return 0;
        }
        if (target instanceof Hero hero) {
            double def = damageType == DamageType.MAGIC
                    ? hero.getMagicDefense()
                    : hero.getPhysicalDefense();
            return rawDamage * 100.0 / (100.0 + def);
        }
        return rawDamage;
    }
}

package com.wzry.combat;

import com.wzry.entity.Entity;
import com.wzry.entity.Hero;
import com.wzry.equipment.Equipment;
import com.wzry.hero.DamageType;
import com.wzry.render.AttackEffectManager;
import com.wzry.render.DamageIndicator;

public final class CombatSystem {
    private CombatSystem() {}

    public static void heroBasicAttack(Hero attacker, Entity target,
                                       DamageIndicator indicators, AttackEffectManager effects) {
        if (target == null || !attacker.canBasicAttack()) {
            return;
        }
        double rawDamage = applyExecuteBonus(attacker, target, attacker.getEffectiveBasicDamage());
        resolveHeroAttack(attacker, target, AttackType.HERO_BASIC, rawDamage, attacker.getDamageType(),
                indicators, effects);
        attacker.startBasicAttackCooldown();
    }

    public static void heroSkillAttack(Hero attacker, Entity target,
                                       DamageIndicator indicators, AttackEffectManager effects) {
        if (target == null || !attacker.canUseSkill()) {
            return;
        }
        double rawDamage = applyExecuteBonus(attacker, target, attacker.getEffectiveSkillDamage());
        resolveHeroAttack(attacker, target, AttackType.HERO_SKILL, rawDamage, attacker.getDamageType(),
                indicators, effects);
        attacker.startSkillCooldown();
    }

    public static void towerAttack(Entity tower, Entity target,
                                   DamageIndicator indicators, AttackEffectManager effects) {
        resolveAttack(tower, target, AttackType.TOWER, AttackType.TOWER.getDamage(), DamageType.PHYSICAL,
                indicators, effects);
    }

    public static void minionAttack(Entity minion, Entity target,
                                    DamageIndicator indicators, AttackEffectManager effects) {
        resolveAttack(minion, target, AttackType.MINION_BASIC, AttackType.MINION_BASIC.getDamage(),
                DamageType.PHYSICAL, indicators, effects);
    }

    private static double applyExecuteBonus(Hero attacker, Entity target, double rawDamage) {
        if (rawDamage <= 0 || target == null || !target.isAlive()) {
            return rawDamage;
        }
        if (attacker.owns(Equipment.BUSTER) && target.getHp() / target.getMaxHp() <= 0.5) {
            return rawDamage * (1.0 + Equipment.BUSTER.getExecuteBonusRatio());
        }
        return rawDamage;
    }

    private static void resolveHeroAttack(Hero attacker, Entity target, AttackType type, double rawDamage,
                                          DamageType damageType, DamageIndicator indicators,
                                          AttackEffectManager effects) {
        resolveAttack(attacker, target, type, rawDamage, damageType, indicators, effects);
    }

    private static void resolveAttack(Entity attacker, Entity target, AttackType type, double rawDamage,
                                      DamageType damageType, DamageIndicator indicators,
                                      AttackEffectManager effects) {
        if (attacker == null || target == null || !target.isAlive()) {
            return;
        }
        if (rawDamage <= 0) {
            return;
        }
        double finalDamage = DefenseCalculator.applyDefense(target, rawDamage, damageType);
        if (finalDamage <= 0) {
            return;
        }
        boolean wasAlive = target.isAlive();
        target.takeDamage(finalDamage);
        if (wasAlive && !target.isAlive() && target instanceof Hero heroVictim) {
            KillEvents.notifyHeroKilled(attacker, heroVictim);
        }
        indicators.spawn(target, finalDamage, type);
        effects.spawn(attacker, target, type);
    }
}

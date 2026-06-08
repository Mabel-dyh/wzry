package com.wzry.ai;

import com.wzry.combat.CombatSystem;
import com.wzry.combat.TargetSelector;
import com.wzry.config.GameConfig;
import com.wzry.entity.Entity;
import com.wzry.entity.Hero;
import com.wzry.map.MapLayout;

import com.wzry.render.AttackEffectManager;
import com.wzry.render.DamageIndicator;

import java.util.List;
import java.util.function.Predicate;

public class EnemyAI {
    private enum State {
        CHASE,
        ATTACK,
        RETREAT,
        RECALL
    }

    private State state = State.CHASE;

    public void update(Hero enemy, Hero player, List<Entity> allEntities,
                       Predicate<Entity> canAttack, DamageIndicator indicators,
                       AttackEffectManager effects) {
        if (!enemy.isAlive()) {
            return;
        }

        if (enemy.isRecalling()) {
            return;
        }

        double hpRatio = enemy.getHp() / enemy.getMaxHp();
        double distToPlayer = player.isAlive() ? enemy.distanceTo(player) : Double.MAX_VALUE;
        double attackReach = enemy.getRadius() + player.getRadius() + GameConfig.HERO_ATTACK_RANGE;

        if (hpRatio < GameConfig.RETREAT_HP_RATIO) {
            double[] base = MapLayout.crystalPosition(enemy.getTeam());
            if (distanceTo(enemy, base[0], base[1]) <= GameConfig.RECALL_TRIGGER_DISTANCE) {
                state = State.RECALL;
            } else {
                state = State.RETREAT;
            }
        } else if (distToPlayer <= attackReach) {
            state = State.ATTACK;
        } else if (distToPlayer <= 400) {
            state = State.CHASE;
        }

        switch (state) {
            case CHASE -> {
                if (player.isAlive()) {
                    enemy.moveToward(player.getX(), player.getY());
                } else {
                    double[] base = MapLayout.crystalPosition(player.getTeam());
                    enemy.moveToward(base[0], base[1]);
                }
            }
            case ATTACK -> {
                Entity target = TargetSelector.findHeroBasicAttackTarget(enemy, allEntities, canAttack);
                if (target != null) {
                    if (enemy.canUseSkill()) {
                        Entity skillTarget = TargetSelector.findHeroSkillAttackTarget(enemy, allEntities, canAttack);
                        CombatSystem.heroSkillAttack(enemy, skillTarget, indicators, effects);
                    } else if (enemy.canBasicAttack()) {
                        CombatSystem.heroBasicAttack(enemy, target, indicators, effects);
                    }
                } else if (enemy.canUseSkill()) {
                    Entity skillTarget = TargetSelector.findHeroSkillAttackTarget(enemy, allEntities, canAttack);
                    if (skillTarget != null) {
                        CombatSystem.heroSkillAttack(enemy, skillTarget, indicators, effects);
                    }
                }
            }
            case RETREAT -> {
                double[] base = MapLayout.crystalPosition(enemy.getTeam());
                enemy.moveToward(base[0], base[1]);
            }
            case RECALL -> {
                if (!enemy.isRecalling()) {
                    enemy.startRecall();
                }
            }
        }
    }

    private double distanceTo(Hero hero, double tx, double ty) {
        double dx = hero.getX() - tx;
        double dy = hero.getY() - ty;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public void reset() {
        state = State.CHASE;
    }
}

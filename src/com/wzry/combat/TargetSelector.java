package com.wzry.combat;

import com.wzry.entity.Entity;
import com.wzry.entity.EntityType;
import com.wzry.entity.Hero;
import com.wzry.entity.Minion;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class TargetSelector {
    private TargetSelector() {}

    public static Entity findHeroBasicAttackTarget(Hero attacker, List<Entity> candidates, Predicate<Entity> canAttack) {
        return findHeroAttackTarget(attacker, candidates, canAttack, attacker.getBasicAttackRange());
    }

    public static Entity findHeroSkillAttackTarget(Hero attacker, List<Entity> candidates, Predicate<Entity> canAttack) {
        return findHeroAttackTarget(attacker, candidates, canAttack, attacker.getSkillAttackRange());
    }

    public static Entity findHeroAttackTarget(Hero attacker, List<Entity> candidates,
                                              Predicate<Entity> canAttack, double range) {
        return candidates.stream()
                .filter(e -> e.isAlive() && e.getTeam() != attacker.getTeam())
                .filter(e -> attacker.distanceTo(e) <= attacker.getRadius() + e.getRadius() + range)
                .filter(canAttack)
                .min(Comparator
                        .comparingInt((Entity e) -> heroPriority(e))
                        .thenComparingDouble(attacker::distanceTo))
                .orElse(null);
    }

    public static Entity findTowerAttackTarget(Entity tower, List<Entity> candidates) {
        List<Entity> inRange = candidates.stream()
                .filter(e -> e.isAlive() && e.getTeam() != tower.getTeam())
                .filter(e -> tower.distanceTo(e) <= tower.getRadius() + e.getRadius() + getTowerRange())
                .collect(Collectors.toList());

        Entity minion = inRange.stream()
                .filter(e -> e.getType() == EntityType.MINION)
                .min(Comparator.comparingDouble(tower::distanceTo))
                .orElse(null);
        if (minion != null) {
            return minion;
        }

        return inRange.stream()
                .filter(e -> e.getType() == EntityType.HERO)
                .min(Comparator.comparingDouble(tower::distanceTo))
                .orElse(null);
    }

    public static Entity findMinionAttackTarget(Minion attacker, List<Entity> candidates, Predicate<Entity> canAttack) {
        return candidates.stream()
                .filter(e -> e.isAlive() && e.getTeam() != attacker.getTeam())
                .filter(e -> isMinionTargetType(e.getType()))
                .filter(e -> isWithinMinionRange(attacker, e))
                .filter(canAttack)
                .min(Comparator
                        .comparingInt((Entity e) -> minionTargetPriority(e))
                        .thenComparingDouble(attacker::distanceTo))
                .orElse(null);
    }

    public static boolean hasMinionTargetInRange(Minion attacker, List<Entity> candidates, Predicate<Entity> canAttack) {
        return findMinionAttackTarget(attacker, candidates, canAttack) != null;
    }

    private static boolean isMinionTargetType(EntityType type) {
        return type == EntityType.MINION
                || type == EntityType.HERO
                || type == EntityType.TOWER
                || type == EntityType.CRYSTAL;
    }

    private static boolean isWithinMinionRange(Minion attacker, Entity target) {
        return attacker.distanceTo(target) <= attacker.getRadius() + target.getRadius() + getMinionRange();
    }

    /** 小兵优先打小兵（交汇时互相缠斗），其次英雄，再塔，最后水晶 */
    private static int minionTargetPriority(Entity entity) {
        return switch (entity.getType()) {
            case MINION -> 0;
            case HERO -> 1;
            case TOWER -> 2;
            case CRYSTAL -> 3;
        };
    }

    private static int heroPriority(Entity entity) {
        return switch (entity.getType()) {
            case HERO -> 0;
            case TOWER -> 1;
            case MINION -> 2;
            case CRYSTAL -> 1;
        };
    }

    private static double getTowerRange() {
        return com.wzry.config.GameConfig.TOWER_ATTACK_RANGE;
    }

    private static double getMinionRange() {
        return com.wzry.config.GameConfig.MINION_ATTACK_RANGE;
    }
}

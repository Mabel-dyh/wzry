package com.wzry.entity;

import com.wzry.config.GameConfig;

public class Tower extends Entity {
    private final TowerKind kind;
    private long attackCooldownMs;

    public Tower(Team team, TowerKind kind, double x, double y) {
        super(team, EntityType.TOWER, x, y,
                kind == TowerKind.OUTER ? GameConfig.OUTER_TOWER_HP : GameConfig.INNER_TOWER_HP);
        this.kind = kind;
    }

    public TowerKind getKind() {
        return kind;
    }

    public long getAttackCooldownMs() {
        return attackCooldownMs;
    }

    public void setAttackCooldownMs(long attackCooldownMs) {
        this.attackCooldownMs = attackCooldownMs;
    }

    public void tickCooldown(long deltaMs) {
        if (attackCooldownMs > 0) {
            attackCooldownMs = Math.max(0, attackCooldownMs - deltaMs);
        }
    }

    public boolean canAttack() {
        return isAlive() && attackCooldownMs <= 0;
    }

    @Override
    public String getSpriteKey() {
        String side = getTeam() == Team.BLUE ? "blue" : "red";
        String tier = kind == TowerKind.OUTER ? "outer" : "inner";
        return "tower_" + tier + "_" + side;
    }
}

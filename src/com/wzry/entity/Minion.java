package com.wzry.entity;

import com.wzry.config.GameConfig;

public class Minion extends MovableEntity {
    private final double[][] path;
    private int pathIndex;
    private long attackCooldownMs;

    public Minion(Team team, double x, double y, double[][] path) {
        super(team, EntityType.MINION, x, y, GameConfig.MINION_MAX_HP, GameConfig.MINION_SPEED);
        this.path = path;
        this.pathIndex = 1;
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

    public void advanceAlongPath() {
        if (!isAlive() || pathIndex >= path.length) {
            return;
        }
        double[] target = path[pathIndex];
        moveToward(target[0], target[1]);
        if (distanceTo(target[0], target[1]) < getSpeed()) {
            pathIndex++;
        }
    }

    private double distanceTo(double tx, double ty) {
        double dx = getX() - tx;
        double dy = getY() - ty;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String getSpriteKey() {
        return "minion_" + (getTeam() == Team.BLUE ? "blue" : "red");
    }
}

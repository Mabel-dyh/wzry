package com.wzry.entity;

import com.wzry.config.GameConfig;

public abstract class Entity {
    private static int nextId = 1;

    private final int id;
    private final Team team;
    private final EntityType type;
    private double x;
    private double y;
    private double hp;
    private final double maxHp;
    private boolean alive = true;
    private boolean killRewardGranted = false;

    protected Entity(Team team, EntityType type, double x, double y, double maxHp) {
        this.id = nextId++;
        this.team = team;
        this.type = type;
        this.x = x;
        this.y = y;
        this.hp = maxHp;
        this.maxHp = maxHp;
    }

    public int getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public EntityType getType() {
        return type;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getHp() {
        return hp;
    }

    public double getMaxHp() {
        return maxHp;
    }

    public boolean isAlive() {
        return alive;
    }

    public double getRadius() {
        return switch (type) {
            case HERO -> GameConfig.ENTITY_RADIUS;
            case MINION -> 14;
            case TOWER -> 28;
            case CRYSTAL -> 32;
        };
    }

    public void takeDamage(double amount) {
        if (!alive || amount <= 0) {
            return;
        }
        hp -= amount;
        if (hp <= 0) {
            hp = 0;
            alive = false;
            onDeath();
        }
    }

    public void healFull() {
        hp = maxHp;
        alive = true;
    }

    public void heal(double amount) {
        if (!alive || amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    protected void onDeath() {
    }

    public boolean tryGrantKillReward() {
        if (alive || killRewardGranted) {
            return false;
        }
        killRewardGranted = true;
        return true;
    }

    public void resetKillRewardFlag() {
        killRewardGranted = false;
    }

    public double distanceTo(Entity other) {
        double dx = x - other.x;
        double dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public abstract String getSpriteKey();
}

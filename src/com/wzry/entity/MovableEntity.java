package com.wzry.entity;

import com.wzry.config.GameConfig;
import com.wzry.map.MapLayout;

public abstract class MovableEntity extends Entity {
    protected double speed;

    protected MovableEntity(Team team, EntityType type, double x, double y, double maxHp, double speed) {
        super(team, type, x, y, maxHp);
        this.speed = speed;
    }

    public void moveToward(double targetX, double targetY) {
        if (!isAlive()) {
            return;
        }
        double dx = targetX - getX();
        double dy = targetY - getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist <= speed || dist == 0) {
            setX(targetX);
            setY(targetY);
            return;
        }
        setX(getX() + dx / dist * speed);
        setY(getY() + dy / dist * speed);
        MapLayout.clampPosition(this);
    }

    public void moveByDirection(double dirX, double dirY) {
        if (!isAlive()) {
            return;
        }
        double length = Math.sqrt(dirX * dirX + dirY * dirY);
        if (length == 0) {
            return;
        }
        setX(getX() + dirX / length * speed);
        setY(getY() + dirY / length * speed);
        MapLayout.clampPosition(this);
    }

    public double getSpeed() {
        return speed;
    }
}

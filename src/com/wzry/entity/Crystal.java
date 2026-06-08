package com.wzry.entity;

import com.wzry.config.GameConfig;

public class Crystal extends Entity {
    public Crystal(Team team, double x, double y) {
        super(team, EntityType.CRYSTAL, x, y, GameConfig.CRYSTAL_HP);
    }

    @Override
    public String getSpriteKey() {
        return "crystal_" + (getTeam() == Team.BLUE ? "blue" : "red");
    }
}

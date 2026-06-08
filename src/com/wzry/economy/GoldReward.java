package com.wzry.economy;

import com.wzry.entity.Entity;
import com.wzry.entity.EntityType;
import com.wzry.entity.Tower;
import com.wzry.entity.TowerKind;

public final class GoldReward {
    private GoldReward() {}

    public static final int MINION = 40;
    public static final int HERO = 300;
    public static final int OUTER_TOWER = 150;
    public static final int INNER_TOWER = 220;

    public static int forEntity(Entity entity) {
        return switch (entity.getType()) {
            case MINION -> MINION;
            case HERO -> HERO;
            case TOWER -> ((Tower) entity).getKind() == TowerKind.OUTER ? OUTER_TOWER : INNER_TOWER;
            default -> 0;
        };
    }

    public static boolean grantsGold(Entity entity) {
        EntityType type = entity.getType();
        return type == EntityType.MINION || type == EntityType.HERO || type == EntityType.TOWER;
    }
}

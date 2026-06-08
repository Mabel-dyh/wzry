package com.wzry.config;

public final class GameConfig {
    private GameConfig() {}

    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 700;
    public static final int TARGET_FPS = 60;
    public static final long FRAME_MS = 1000L / TARGET_FPS;

    /** 等距投影：screen = origin + (wx ± wy) * scale */
    public static final double ISO_SCALE_X = 0.55;
    public static final double ISO_SCALE_Y = 0.275;
    public static final int ISO_ORIGIN_X = 600;
    public static final int ISO_ORIGIN_Y = 100;

    public static final double HERO_MAX_HP = 1000;
    /** 伤害数值见 {@link com.wzry.combat.AttackType} */
    public static final double HERO_ATTACK_RANGE = 80;
    public static final double HERO_SKILL_RANGE = 100;
    public static final double HERO_SPEED = 3.0;
    public static final long HERO_ATTACK_COOLDOWN_MS = 800;
    public static final long HERO_SKILL_COOLDOWN_MS = 5000;
    public static final long RECALL_DURATION_MS = 3000;
    public static final long HERO_RESPAWN_MS = 10000;
    public static final long DAMAGE_NUMBER_DURATION_MS = 500;

    public static final double TOWER_ATTACK_RANGE = 150;
    public static final long TOWER_ATTACK_COOLDOWN_MS = 1000;
    public static final double OUTER_TOWER_HP = 2000;
    public static final double INNER_TOWER_HP = 1500;
    public static final double CRYSTAL_HP = 3000;

    public static final double MINION_MAX_HP = 300;
    public static final double MINION_ATTACK_RANGE = 60;
    public static final double MINION_SPEED = 2.0;
    public static final long MINION_ATTACK_COOLDOWN_MS = 1000;
    public static final long MINION_SPAWN_INTERVAL_MS = 30000;
    public static final int MINIONS_PER_WAVE = 3;

    public static final double ENTITY_RADIUS = 20;
    public static final double RETREAT_HP_RATIO = 0.3;
    public static final double RECALL_TRIGGER_DISTANCE = 80;

    /** 英雄在己方水晶该范围内每秒回复最大生命值的比例 */
    public static final double CRYSTAL_HEAL_RANGE = 130;
    public static final double CRYSTAL_HEAL_RATE_PER_SECOND = 0.20;
}

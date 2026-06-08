package com.wzry.entity;

import com.wzry.config.GameConfig;
import com.wzry.equipment.Equipment;
import com.wzry.hero.DamageType;
import com.wzry.hero.HeroTemplate;
import com.wzry.map.MapLayout;

import java.util.EnumSet;
import java.util.Set;

public class Hero extends MovableEntity {
    private final HeroTemplate template;
    private final double spawnX;
    private final double spawnY;
    private long attackCooldownMs;
    private long skillCooldownMs;
    private boolean recalling;
    private long recallElapsedMs;
    private long respawnRemainingMs;
    private final boolean playerControlled;
    private final EnumSet<Equipment> equipment = EnumSet.noneOf(Equipment.class);

    public Hero(Team team, double x, double y, boolean playerControlled, HeroTemplate template) {
        super(team, EntityType.HERO, x, y, template.getMaxHp(), GameConfig.HERO_SPEED);
        this.template = template;
        this.spawnX = x;
        this.spawnY = y;
        this.playerControlled = playerControlled;
    }

    public HeroTemplate getTemplate() {
        return template;
    }

    public String getDisplayName() {
        return template.getDisplayName();
    }

    public double getPhysicalDefense() {
        double bonus = equipment.stream().mapToDouble(Equipment::getPhysicalDefenseBonus).sum();
        return template.getDefense() + bonus;
    }

    public double getMagicDefense() {
        double bonus = equipment.stream().mapToDouble(Equipment::getMagicDefenseBonus).sum();
        return template.getDefense() + bonus;
    }

    /** 兼容旧调用，返回物理防御 */
    public double getDefense() {
        return getPhysicalDefense();
    }

    public DamageType getDamageType() {
        return template.getDamageType();
    }

    public boolean isPlayerControlled() {
        return playerControlled;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public boolean owns(Equipment item) {
        return equipment.contains(item);
    }

    public boolean equip(Equipment item) {
        return equipment.add(item);
    }

    public void clearEquipment() {
        equipment.clear();
    }

    public Set<Equipment> getEquipment() {
        return EnumSet.copyOf(equipment);
    }

    public double getBasicAttackRange() {
        return GameConfig.HERO_ATTACK_RANGE;
    }

    public double getSkillAttackRange() {
        return GameConfig.HERO_SKILL_RANGE;
    }

    public double getEffectiveBasicDamage() {
        double bonus = equipment.stream().mapToDouble(Equipment::getBasicDamageBonus).sum();
        return template.getBasicDamage() + bonus;
    }

    public double getEffectiveSkillDamage() {
        double damage = template.getSkillDamage();
        double multiplier = equipment.stream().mapToDouble(Equipment::getSkillDamageMultiplier).sum();
        return damage * (1.0 + multiplier);
    }

    public long getEffectiveSkillCooldownMs() {
        long cd = GameConfig.HERO_SKILL_COOLDOWN_MS;
        double reduceRatio = equipment.stream().mapToDouble(Equipment::getSkillCooldownReduceRatio).sum();
        cd = (long) (cd * (1.0 - Math.min(0.8, reduceRatio)));
        return Math.max(1000, cd);
    }

    public long getAttackCooldownMs() {
        return attackCooldownMs;
    }

    public long getSkillCooldownMs() {
        return skillCooldownMs;
    }

    public boolean isRecalling() {
        return recalling;
    }

    public long getRecallElapsedMs() {
        return recallElapsedMs;
    }

    public double getRecallProgress() {
        return Math.min(1.0, (double) recallElapsedMs / GameConfig.RECALL_DURATION_MS);
    }

    public boolean isWaitingRespawn() {
        return !isAlive() && respawnRemainingMs > 0;
    }

    public double getRespawnSecondsRemaining() {
        return Math.max(0, respawnRemainingMs / 1000.0);
    }

    public void tickCooldowns(long deltaMs) {
        if (attackCooldownMs > 0) {
            attackCooldownMs = Math.max(0, attackCooldownMs - deltaMs);
        }
        if (skillCooldownMs > 0) {
            skillCooldownMs = Math.max(0, skillCooldownMs - deltaMs);
        }
    }

    public void tickRespawn(long deltaMs) {
        if (isAlive() || respawnRemainingMs <= 0) {
            return;
        }
        respawnRemainingMs -= deltaMs;
        if (respawnRemainingMs <= 0) {
            respawn();
        }
    }

    public void respawn() {
        respawnRemainingMs = 0;
        setX(spawnX);
        setY(spawnY);
        healFull();
        cancelRecall();
        attackCooldownMs = 0;
        skillCooldownMs = 0;
        resetKillRewardFlag();
        MapLayout.clampPosition(this);
    }

    public boolean canBasicAttack() {
        return isAlive() && !recalling && attackCooldownMs <= 0;
    }

    public boolean canUseSkill() {
        return isAlive() && !recalling && skillCooldownMs <= 0;
    }

    public void startBasicAttackCooldown() {
        attackCooldownMs = GameConfig.HERO_ATTACK_COOLDOWN_MS;
    }

    public void startSkillCooldown() {
        skillCooldownMs = getEffectiveSkillCooldownMs();
    }

    public void startRecall() {
        if (!isAlive() || recalling) {
            return;
        }
        recalling = true;
        recallElapsedMs = 0;
    }

    public void cancelRecall() {
        recalling = false;
        recallElapsedMs = 0;
    }

    public boolean tickRecall(long deltaMs) {
        if (!recalling) {
            return false;
        }
        recallElapsedMs += deltaMs;
        if (recallElapsedMs >= GameConfig.RECALL_DURATION_MS) {
            completeRecall();
            return true;
        }
        return false;
    }

    public void completeRecall() {
        recalling = false;
        recallElapsedMs = 0;
        double[] pos = MapLayout.crystalPosition(getTeam());
        setX(pos[0]);
        setY(pos[1]);
        healFull();
    }

    public void interruptRecall() {
        if (recalling) {
            cancelRecall();
        }
    }

    @Override
    protected void onDeath() {
        cancelRecall();
        respawnRemainingMs = GameConfig.HERO_RESPAWN_MS;
    }

    @Override
    public void takeDamage(double amount) {
        interruptRecall();
        super.takeDamage(amount);
    }

    @Override
    public String getSpriteKey() {
        return switch (template.getRole()) {
            case MAGE -> "hero_" + (getTeam() == Team.BLUE ? "blue" : "red");
            case MARKSMAN -> "hero_" + (getTeam() == Team.BLUE ? "blue" : "red");
            case WARRIOR -> "hero_" + (getTeam() == Team.BLUE ? "blue" : "red");
        };
    }
}

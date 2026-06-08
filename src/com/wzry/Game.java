package com.wzry;

import com.wzry.ai.EnemyAI;
import com.wzry.combat.CombatSystem;
import com.wzry.combat.TargetSelector;
import com.wzry.combat.TowerChain;
import com.wzry.config.GameConfig;
import com.wzry.combat.KillEvents;
import com.wzry.db.BattleLogDao;
import com.wzry.db.UserSession;
import com.wzry.entity.Crystal;
import com.wzry.entity.Entity;
import com.wzry.entity.Hero;
import com.wzry.entity.Minion;
import com.wzry.entity.Team;
import com.wzry.entity.Tower;
import com.wzry.entity.TowerKind;
import com.wzry.economy.GoldReward;
import com.wzry.economy.PlayerEconomy;
import com.wzry.equipment.Equipment;
import com.wzry.game.MatchStats;
import com.wzry.hero.HeroTemplate;
import com.wzry.input.InputState;
import com.wzry.map.MapLayout;
import com.wzry.render.AttackEffectManager;
import com.wzry.render.DamageIndicator;
import com.wzry.render.GoldEffectManager;
import com.wzry.spawn.MinionSpawner;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Game {
    private final List<Entity> entities = new CopyOnWriteArrayList<>();
    private final TowerChain towerChain = new TowerChain();
    private final MinionSpawner minionSpawner = new MinionSpawner();
    private final EnemyAI enemyAI = new EnemyAI();
    private final DamageIndicator damageIndicator = new DamageIndicator();
    private final AttackEffectManager attackEffects = new AttackEffectManager();
    private final GoldEffectManager goldEffects = new GoldEffectManager();
    private final PlayerEconomy playerEconomy = new PlayerEconomy();
    private final MatchStats matchStats = new MatchStats();

    private Hero playerHero;
    private Hero enemyHero;
    private GamePhase phase = GamePhase.MAIN_MENU;
    private boolean playerWon;
    private boolean surrendered;
    private Runnable onReturnToMainMenu;
    private Runnable onReturnToHeroSelect;

    public Game() {
    }

    public void setOnReturnToMainMenu(Runnable onReturnToMainMenu) {
        this.onReturnToMainMenu = onReturnToMainMenu;
    }

    public void setOnReturnToHeroSelect(Runnable onReturnToHeroSelect) {
        this.onReturnToHeroSelect = onReturnToHeroSelect;
    }

    public synchronized void returnToMainMenu() {
        entities.clear();
        playerHero = null;
        enemyHero = null;
        surrendered = false;
        phase = GamePhase.MAIN_MENU;
        if (onReturnToMainMenu != null) {
            onReturnToMainMenu.run();
        }
    }

    public synchronized void openHeroSelect() {
        phase = GamePhase.HERO_SELECT;
        if (onReturnToHeroSelect != null) {
            onReturnToHeroSelect.run();
        }
    }

    public synchronized void startMatch(HeroTemplate playerTemplate) {
        HeroTemplate enemyTemplate = HeroTemplate.randomEnemy(playerTemplate);
        initMatch(playerTemplate, enemyTemplate);
        phase = GamePhase.PLAYING;
    }

    public synchronized void surrender() {
        if (phase != GamePhase.PLAYING) {
            return;
        }
        surrendered = true;
        playerWon = false;
        phase = GamePhase.GAME_OVER;
        persistBattleLog(false);
    }

    public synchronized void returnToHeroSelect() {
        openHeroSelect();
    }

    private void initMatch(HeroTemplate playerTemplate, HeroTemplate enemyTemplate) {
        entities.clear();
        phase = GamePhase.PLAYING;
        playerWon = false;
        surrendered = false;
        minionSpawner.reset();
        enemyAI.reset();
        damageIndicator.clear();
        attackEffects.clear();
        goldEffects.clear();
        playerEconomy.reset();
        matchStats.reset();
        KillEvents.setListener(this::handleHeroKill);
        playerHero = new Hero(Team.BLUE, MapLayout.BLUE_HERO_SPAWN_X, MapLayout.BLUE_HERO_SPAWN_Y, true, playerTemplate);
        enemyHero = new Hero(Team.RED, MapLayout.RED_HERO_SPAWN_X, MapLayout.RED_HERO_SPAWN_Y, false, enemyTemplate);
        playerHero.clearEquipment();

        Tower blueOuter = new Tower(Team.BLUE, TowerKind.OUTER, MapLayout.BLUE_OUTER_TOWER_X, MapLayout.BLUE_OUTER_TOWER_Y);
        Tower blueInner = new Tower(Team.BLUE, TowerKind.INNER, MapLayout.BLUE_INNER_TOWER_X, MapLayout.BLUE_INNER_TOWER_Y);
        Crystal blueCrystal = new Crystal(Team.BLUE, MapLayout.BLUE_CRYSTAL_X, MapLayout.BLUE_CRYSTAL_Y);

        Tower redOuter = new Tower(Team.RED, TowerKind.OUTER, MapLayout.RED_OUTER_TOWER_X, MapLayout.RED_OUTER_TOWER_Y);
        Tower redInner = new Tower(Team.RED, TowerKind.INNER, MapLayout.RED_INNER_TOWER_X, MapLayout.RED_INNER_TOWER_Y);
        Crystal redCrystal = new Crystal(Team.RED, MapLayout.RED_CRYSTAL_X, MapLayout.RED_CRYSTAL_Y);

        entities.add(playerHero);
        entities.add(enemyHero);
        entities.add(blueOuter);
        entities.add(blueInner);
        entities.add(blueCrystal);
        entities.add(redOuter);
        entities.add(redInner);
        entities.add(redCrystal);

        towerChain.bind(blueOuter, blueInner, blueCrystal, redOuter, redInner, redCrystal);
        entities.addAll(minionSpawner.spawnInitialWave());
    }

    public synchronized void update(long deltaMs, InputState input) {
        if (phase == GamePhase.MAIN_MENU || phase == GamePhase.HERO_SELECT) {
            return;
        }

        if (phase == GamePhase.GAME_OVER) {
            if (input.consumeRestart()) {
                returnToMainMenu();
            }
            return;
        }

        processPlayerInput(input, deltaMs);
        updateHeroes(deltaMs);
        enemyAI.update(enemyHero, playerHero, entities,
                e -> towerChain.canBeAttackedBy(e, enemyHero.getTeam()), damageIndicator, attackEffects);
        updateTowers(deltaMs);
        updateMinions(deltaMs);
        spawnMinions(deltaMs);
        damageIndicator.tick(deltaMs);
        attackEffects.tick(deltaMs);
        goldEffects.tick(deltaMs);
        processKillRewards();
        removeDeadEntities();
        checkGameOver();
    }

    private void processPlayerInput(InputState input, long deltaMs) {
        if (!playerHero.isAlive()) {
            return;
        }

        double dx = 0;
        double dy = 0;
        if (!playerHero.isRecalling()) {
            if (input.isKeyDown(KeyEvent.VK_W)) {
                dy -= 1;
            }
            if (input.isKeyDown(KeyEvent.VK_S)) {
                dy += 1;
            }
            if (input.isKeyDown(KeyEvent.VK_A)) {
                dx -= 1;
            }
            if (input.isKeyDown(KeyEvent.VK_D)) {
                dx += 1;
            }
            if (dx != 0 || dy != 0) {
                playerHero.moveByDirection(dx, dy);
            }
        }

        if (input.consumeAttack()) {
            Entity target = TargetSelector.findHeroBasicAttackTarget(
                    playerHero, entities, e -> towerChain.canBeAttackedBy(e, playerHero.getTeam()));
            CombatSystem.heroBasicAttack(playerHero, target, damageIndicator, attackEffects);
        }

        if (input.consumeSkill()) {
            Entity target = TargetSelector.findHeroSkillAttackTarget(
                    playerHero, entities, e -> towerChain.canBeAttackedBy(e, playerHero.getTeam()));
            CombatSystem.heroSkillAttack(playerHero, target, damageIndicator, attackEffects);
        }

        if (input.consumeRecall()) {
            playerHero.startRecall();
        }

        playerHero.tickRecall(deltaMs);
    }

    private void updateHeroes(long deltaMs) {
        for (Entity entity : entities) {
            if (entity instanceof Hero hero) {
                hero.tickRespawn(deltaMs);
                if (hero.isAlive()) {
                    hero.tickCooldowns(deltaMs);
                    tickCrystalRegen(hero, deltaMs);
                    if (hero != playerHero) {
                        hero.tickRecall(deltaMs);
                    }
                }
            }
        }
    }

    private void tickCrystalRegen(Hero hero, long deltaMs) {
        if (hero.getHp() >= hero.getMaxHp()) {
            return;
        }
        Crystal crystal = hero.getTeam() == Team.BLUE
                ? towerChain.getBlueCrystal()
                : towerChain.getRedCrystal();
        if (crystal == null || !crystal.isAlive()) {
            return;
        }
        double reach = GameConfig.CRYSTAL_HEAL_RANGE + hero.getRadius() + crystal.getRadius();
        if (hero.distanceTo(crystal) > reach) {
            return;
        }
        double healAmount = hero.getMaxHp() * GameConfig.CRYSTAL_HEAL_RATE_PER_SECOND * deltaMs / 1000.0;
        hero.heal(healAmount);
    }

    private void updateTowers(long deltaMs) {
        for (Entity entity : entities) {
            if (!(entity instanceof Tower tower) || !tower.isAlive()) {
                continue;
            }
            tower.tickCooldown(deltaMs);
            if (!tower.canAttack()) {
                continue;
            }
            Entity target = TargetSelector.findTowerAttackTarget(tower, entities);
            if (target != null) {
                CombatSystem.towerAttack(tower, target, damageIndicator, attackEffects);
                tower.setAttackCooldownMs(GameConfig.TOWER_ATTACK_COOLDOWN_MS);
            }
        }
    }

    private void updateMinions(long deltaMs) {
        for (Entity entity : entities) {
            if (!(entity instanceof Minion minion) || !minion.isAlive()) {
                continue;
            }
            minion.tickCooldown(deltaMs);
            Entity target = TargetSelector.findMinionAttackTarget(
                    minion, entities, e -> towerChain.canBeAttackedBy(e, minion.getTeam()));
            if (target != null) {
                if (minion.canAttack()) {
                    CombatSystem.minionAttack(minion, target, damageIndicator, attackEffects);
                    minion.setAttackCooldownMs(GameConfig.MINION_ATTACK_COOLDOWN_MS);
                }
            } else {
                minion.advanceAlongPath();
            }
        }
    }

    private void spawnMinions(long deltaMs) {
        List<Minion> spawned = minionSpawner.tick(deltaMs);
        entities.addAll(spawned);
    }

    private void processKillRewards() {
        for (Entity entity : entities) {
            if (entity.getTeam() != Team.RED) {
                continue;
            }
            if (!GoldReward.grantsGold(entity) || !entity.tryGrantKillReward()) {
                continue;
            }
            int reward = GoldReward.forEntity(entity);
            if (reward <= 0) {
                continue;
            }
            playerEconomy.addGold(reward);
            goldEffects.spawn(entity.getX(), entity.getY(), reward);
        }
    }

    public synchronized boolean tryBuyEquipmentAt(int mouseX, int mouseY) {
        if (phase != GamePhase.PLAYING) {
            return false;
        }
        Equipment item = com.wzry.ui.ShopRenderer.hitTest(mouseX, mouseY);
        if (item == null || playerHero.owns(item)) {
            return false;
        }
        if (!playerEconomy.spend(item.getCost())) {
            return false;
        }
        playerHero.equip(item);
        return true;
    }

    private void removeDeadEntities() {
        entities.removeIf(e -> !e.isAlive()
                && !(e instanceof Hero)
                && !(e instanceof Crystal));
        towerChain.refreshFromLists(entities);
    }

    private void checkGameOver() {
        Crystal blue = towerChain.getBlueCrystal();
        Crystal red = towerChain.getRedCrystal();
        if (red != null && !red.isAlive()) {
            phase = GamePhase.GAME_OVER;
            playerWon = true;
            persistBattleLog(true);
        } else if (blue != null && !blue.isAlive()) {
            phase = GamePhase.GAME_OVER;
            playerWon = false;
            persistBattleLog(false);
        }
    }

    private void handleHeroKill(Entity killer, Hero victim) {
        if (victim.isPlayerControlled()) {
            matchStats.addDeath();
        }
        if (killer instanceof Hero heroKiller
                && heroKiller.isPlayerControlled()
                && victim.getTeam() != heroKiller.getTeam()) {
            matchStats.addKill();
        }
    }

    private void persistBattleLog(boolean won) {
        if (matchStats.isSaved() || !UserSession.isLoggedIn()) {
            return;
        }
        try {
            BattleLogDao.saveBattle(
                    UserSession.getCurrentUser().getId(),
                    matchStats.getKills(),
                    matchStats.getDeaths(),
                    won);
            matchStats.markSaved();
        } catch (Exception e) {
            System.err.println("保存战斗日志失败: " + e.getMessage());
        }
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public Hero getPlayerHero() {
        return playerHero;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public boolean isPlayerWon() {
        return playerWon;
    }

    public boolean isSurrendered() {
        return surrendered;
    }

    public synchronized boolean trySurrenderAt(int mouseX, int mouseY) {
        if (phase != GamePhase.PLAYING) {
            return false;
        }
        if (!com.wzry.ui.SurrenderButtonRenderer.hitTest(mouseX, mouseY)) {
            return false;
        }
        surrender();
        return true;
    }

    public synchronized boolean trySettlementHomeAt(int mouseX, int mouseY) {
        if (phase != GamePhase.GAME_OVER) {
            return false;
        }
        if (!com.wzry.ui.SettlementRenderer.hitHomeButton(mouseX, mouseY)) {
            return false;
        }
        returnToMainMenu();
        return true;
    }

    public DamageIndicator getDamageIndicator() {
        return damageIndicator;
    }

    public AttackEffectManager getAttackEffects() {
        return attackEffects;
    }

    public Hero getEnemyHero() {
        return enemyHero;
    }

    public PlayerEconomy getPlayerEconomy() {
        return playerEconomy;
    }

    public GoldEffectManager getGoldEffects() {
        return goldEffects;
    }

    public MatchStats getMatchStats() {
        return matchStats;
    }
}

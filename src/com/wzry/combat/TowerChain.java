package com.wzry.combat;

import com.wzry.entity.Crystal;
import com.wzry.entity.Entity;
import com.wzry.entity.Team;
import com.wzry.entity.Tower;
import com.wzry.entity.TowerKind;

import java.util.List;

public class TowerChain {
    private Tower blueOuter;
    private Tower blueInner;
    private Crystal blueCrystal;
    private Tower redOuter;
    private Tower redInner;
    private Crystal redCrystal;

    public void bind(Tower blueOuter, Tower blueInner, Crystal blueCrystal,
                     Tower redOuter, Tower redInner, Crystal redCrystal) {
        this.blueOuter = blueOuter;
        this.blueInner = blueInner;
        this.blueCrystal = blueCrystal;
        this.redOuter = redOuter;
        this.redInner = redInner;
        this.redCrystal = redCrystal;
    }

    public boolean canBeAttackedBy(Entity target, Team attackerTeam) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (target.getTeam() == attackerTeam) {
            return false;
        }

        Team defendingTeam = target.getTeam();
        Tower outer = defendingTeam == Team.BLUE ? blueOuter : redOuter;
        Tower inner = defendingTeam == Team.BLUE ? blueInner : redInner;
        Crystal crystal = defendingTeam == Team.BLUE ? blueCrystal : redCrystal;

        if (target instanceof Tower tower) {
            if (tower.getKind() == TowerKind.OUTER) {
                return true;
            }
            return outer == null || !outer.isAlive();
        }

        if (target instanceof Crystal) {
            if (outer != null && outer.isAlive()) {
                return false;
            }
            return inner == null || !inner.isAlive();
        }

        return true;
    }

    public void refreshFromLists(List<Entity> entities) {
        blueOuter = findTower(entities, Team.BLUE, TowerKind.OUTER);
        blueInner = findTower(entities, Team.BLUE, TowerKind.INNER);
        blueCrystal = findCrystal(entities, Team.BLUE);
        redOuter = findTower(entities, Team.RED, TowerKind.OUTER);
        redInner = findTower(entities, Team.RED, TowerKind.INNER);
        redCrystal = findCrystal(entities, Team.RED);
    }

    private Tower findTower(List<Entity> entities, Team team, TowerKind kind) {
        return entities.stream()
                .filter(e -> e instanceof Tower)
                .map(e -> (Tower) e)
                .filter(t -> t.getTeam() == team && t.getKind() == kind)
                .findFirst()
                .orElse(null);
    }

    private Crystal findCrystal(List<Entity> entities, Team team) {
        return entities.stream()
                .filter(e -> e instanceof Crystal)
                .map(e -> (Crystal) e)
                .filter(c -> c.getTeam() == team)
                .findFirst()
                .orElse(null);
    }

    public Crystal getBlueCrystal() {
        return blueCrystal;
    }

    public Crystal getRedCrystal() {
        return redCrystal;
    }
}

package com.wzry.spawn;

import com.wzry.config.GameConfig;
import com.wzry.entity.Minion;
import com.wzry.entity.Team;
import com.wzry.map.MapLayout;

import java.util.ArrayList;
import java.util.List;

public class MinionSpawner {
    private long accumulatorMs;

    public void reset() {
        accumulatorMs = 0;
    }

    /** 开局立即刷一波 */
    public List<Minion> spawnInitialWave() {
        return createWave();
    }

    public List<Minion> tick(long deltaMs) {
        accumulatorMs += deltaMs;
        if (accumulatorMs < GameConfig.MINION_SPAWN_INTERVAL_MS) {
            return List.of();
        }
        accumulatorMs -= GameConfig.MINION_SPAWN_INTERVAL_MS;
        return createWave();
    }

    private List<Minion> createWave() {
        List<Minion> spawned = new ArrayList<>();
        for (int i = 0; i < GameConfig.MINIONS_PER_WAVE; i++) {
            double offset = (i - 1) * 24;
            spawned.add(new Minion(
                    Team.BLUE,
                    MapLayout.BLUE_MINION_SPAWN_X,
                    MapLayout.BLUE_MINION_SPAWN_Y + offset,
                    MapLayout.BLUE_PATH));
            spawned.add(new Minion(
                    Team.RED,
                    MapLayout.RED_MINION_SPAWN_X,
                    MapLayout.RED_MINION_SPAWN_Y + offset,
                    MapLayout.RED_PATH));
        }
        return spawned;
    }
}

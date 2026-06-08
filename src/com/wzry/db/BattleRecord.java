package com.wzry.db;

import java.time.LocalDateTime;

public class BattleRecord {
    private final int id;
    private final int kills;
    private final int deaths;
    private final String result;
    private final LocalDateTime playedAt;

    public BattleRecord(int id, int kills, int deaths, String result, LocalDateTime playedAt) {
        this.id = id;
        this.kills = kills;
        this.deaths = deaths;
        this.result = result;
        this.playedAt = playedAt;
    }

    public int getId() {
        return id;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public String getResult() {
        return result;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    public String getResultLabel() {
        return "WIN".equals(result) ? "胜利" : "失败";
    }
}

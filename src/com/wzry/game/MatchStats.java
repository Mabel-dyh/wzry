package com.wzry.game;

public final class MatchStats {
    private int kills;
    private int deaths;
    private boolean saved;

    public void reset() {
        kills = 0;
        deaths = 0;
        saved = false;
    }

    public void addKill() {
        kills++;
    }

    public void addDeath() {
        deaths++;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public boolean isSaved() {
        return saved;
    }

    public void markSaved() {
        saved = true;
    }
}

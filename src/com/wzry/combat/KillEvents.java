package com.wzry.combat;

import com.wzry.entity.Entity;
import com.wzry.entity.Hero;

public final class KillEvents {
    private static KillListener listener;

    private KillEvents() {}

    public static void setListener(KillListener killListener) {
        listener = killListener;
    }

    public static void clearListener() {
        listener = null;
    }

    static void notifyHeroKilled(Entity killer, Hero victim) {
        if (listener != null) {
            listener.onHeroKilled(killer, victim);
        }
    }
}

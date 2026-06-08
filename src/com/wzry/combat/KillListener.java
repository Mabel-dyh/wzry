package com.wzry.combat;

import com.wzry.entity.Entity;
import com.wzry.entity.Hero;

@FunctionalInterface
public interface KillListener {
    void onHeroKilled(Entity killer, Hero victim);
}

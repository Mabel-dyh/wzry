package com.wzry.input;

import java.util.HashSet;
import java.util.Set;

public class InputState {
    private final Set<Integer> keysDown = new HashSet<>();
    private boolean attackPressed;
    private boolean skillPressed;
    private boolean recallPressed;
    private boolean restartPressed;

    public void keyPressed(int keyCode) {
        keysDown.add(keyCode);
    }

    public void keyReleased(int keyCode) {
        keysDown.remove(keyCode);
    }

    public boolean isKeyDown(int keyCode) {
        return keysDown.contains(keyCode);
    }

    public boolean consumeAttack() {
        if (attackPressed) {
            attackPressed = false;
            return true;
        }
        return false;
    }

    public boolean consumeSkill() {
        if (skillPressed) {
            skillPressed = false;
            return true;
        }
        return false;
    }

    public boolean consumeRecall() {
        if (recallPressed) {
            recallPressed = false;
            return true;
        }
        return false;
    }

    public boolean consumeRestart() {
        if (restartPressed) {
            restartPressed = false;
            return true;
        }
        return false;
    }

    public void triggerAttack() {
        attackPressed = true;
    }

    public void triggerSkill() {
        skillPressed = true;
    }

    public void triggerRecall() {
        recallPressed = true;
    }

    public void triggerRestart() {
        restartPressed = true;
    }
}

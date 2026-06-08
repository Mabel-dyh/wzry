package com.wzry.entity;

public enum Team {
    BLUE,
    RED;

    public Team opposite() {
        return this == BLUE ? RED : BLUE;
    }
}

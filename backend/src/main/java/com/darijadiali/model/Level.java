package com.darijadiali.model;

public enum Level {
    DEBUTANT("debutant"),
    INTERMEDIAIRE("intermediaire"),
    AVANCE("avance");

    private final String code;

    Level(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Level fromCode(String code) {
        for (Level level : values()) {
            if (level.code.equals(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Niveau inconnu : " + code);
    }
}

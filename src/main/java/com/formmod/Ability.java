package com.formmod;

/** Кулдауны и длительность трансформации указаны в тиках (20 тиков = 1 секунда). */
public enum Ability {
    BLADE("blade", 160, 100, 0xFF5CE1FF),
    GOLEM("golem", 240, 80, 0xFFB0A89A),
    CANNON("cannon", 200, 80, 0xFFFF8A2A),
    VINE("vine", 140, 70, 0xFF5BD65B),
    VOID("void", 1200, 140, 0xFFB45CFF);

    public final String id;
    public final int cooldown;
    public final int duration;
    public final int color;

    Ability(String id, int cooldown, int duration, int color) {
        this.id = id;
        this.cooldown = cooldown;
        this.duration = duration;
        this.color = color;
    }

    public boolean isUltimate() { return this == VOID; }

    public static Ability byIndex(int i) {
        return i >= 0 && i < values().length ? values()[i] : null;
    }
}

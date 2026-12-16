package com.formmod.client;

import com.formmod.Ability;
import com.formmod.FormItem;
import com.formmod.client.minigame.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

public class ClientState {
    private record Form(Ability ability, long start, int duration) {}

    /** Активная трансформация с прогрессом "вырастания" от 0 до 1. */
    public record Active(Ability ability, float age, float grow) {}

    public static long ticks;
    private static final Map<Integer, Form> FORMS = new HashMap<>();
    private static final long[] COOLDOWN_END = new long[Ability.values().length];

    public static void openGame(int token, int game, int index) {
        Ability ability = Ability.byIndex(index);
        if (ability == null) return;
        MinigameScreen screen = switch (game) {
            case 0 -> new TimingGame(token, ability);
            case 1 -> new RunesGame(token, ability);
            default -> new ShardsGame(token, ability);
        };
        Minecraft.getInstance().setScreen(screen);
    }

    public static void transform(int entityId, int index, int duration) {
        Ability ability = Ability.byIndex(index);
        if (ability != null) FORMS.put(entityId, new Form(ability, ticks, duration));
    }

    public static void cooldown(int index, int length) {
        if (Ability.byIndex(index) != null) COOLDOWN_END[index] = ticks + length;
    }

    public static int cooldownLeft(Ability ability) {
        return (int) Math.max(0, COOLDOWN_END[ability.ordinal()] - ticks);
    }

    public static Active active(Player player, float partialTick) {
        Form form = FORMS.get(player.getId());
        if (form == null || !FormItem.isWearing(player)) return null;
        float age = ticks - form.start() + partialTick;
        float left = form.duration() - age;
        if (left <= 0) return null;
        float grow = Math.max(0, Math.min(1, Math.min(age / 8F, left / 8F)));
        return new Active(form.ability(), age, grow);
    }

    public static void reset() {
        FORMS.clear();
        java.util.Arrays.fill(COOLDOWN_END, 0);
    }
}

package com.formmod.server;

import com.formmod.Ability;
import com.formmod.FormItem;
import com.formmod.net.Network;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

/** Сервер сам проверяет надетый FORM, перезарядку и выданную мини-игру. */
public class ServerLogic {
    private record Pending(Ability ability, int token, long start) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Map<UUID, long[]> COOLDOWNS = new HashMap<>();
    private static final Random RANDOM = new Random();

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    public static void request(ServerPlayer player, int index) {
        Ability ability = Ability.byIndex(index);
        if (player == null || ability == null || !player.isAlive() || player.isSpectator()
                || !FormItem.isWearing(player)) return;
        long left = COOLDOWNS.computeIfAbsent(player.getUUID(), u -> new long[Ability.values().length])[index] - now(player);
        if (left > 0) {
            player.displayClientMessage(Component.translatable("message.formmod.cooldown", (left + 19) / 20), true);
            return;
        }
        int token = RANDOM.nextInt();
        PENDING.put(player.getUUID(), new Pending(ability, token, now(player)));
        Network.openGame(player, token, RANDOM.nextInt(3), index);
    }

    public static void result(ServerPlayer player, int token, boolean success) {
        if (player == null) return;
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null || pending.token() != token) return;
        PENDING.remove(player.getUUID());
        if (!player.isAlive() || !FormItem.isWearing(player)) return;

        long time = now(player) - pending.start();
        boolean ok = success && time >= 10 && time <= 800;
        Ability ability = pending.ability();
        int cooldown = ok ? ability.cooldown : 60; // за провал 3 секунды штрафа

        COOLDOWNS.computeIfAbsent(player.getUUID(), u -> new long[Ability.values().length])
                [ability.ordinal()] = now(player) + cooldown;
        Network.cooldown(player, ability.ordinal(), cooldown);

        if (ok) {
            Network.transform(player, ability.ordinal(), ability.duration);
            Abilities.use(player, ability);
        } else {
            player.displayClientMessage(Component.translatable("message.formmod.fail"), true);
        }
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> Abilities.tickVoids());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PENDING.clear();
            COOLDOWNS.clear();
            Abilities.clear();
        });
    }
}

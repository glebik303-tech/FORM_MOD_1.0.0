package com.formmod.net;

import com.formmod.FormMod;
import com.formmod.server.ServerLogic;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class Network {
    public static final ResourceLocation REQUEST = id("request");
    public static final ResourceLocation RESULT = id("result");
    public static final ResourceLocation OPEN_GAME = id("open_game");
    public static final ResourceLocation TRANSFORM = id("transform");
    public static final ResourceLocation COOLDOWN = id("cooldown");

    private static ResourceLocation id(String path) {
        return new ResourceLocation(FormMod.MODID, path);
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(REQUEST, (server, player, handler, buf, sender) -> {
            int ability = buf.readVarInt();
            server.execute(() -> ServerLogic.request(player, ability));
        });
        ServerPlayNetworking.registerGlobalReceiver(RESULT, (server, player, handler, buf, sender) -> {
            int token = buf.readInt();
            boolean success = buf.readBoolean();
            server.execute(() -> ServerLogic.result(player, token, success));
        });
    }

    public static void openGame(ServerPlayer player, int token, int game, int ability) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(token);
        buf.writeVarInt(game);
        buf.writeVarInt(ability);
        ServerPlayNetworking.send(player, OPEN_GAME, buf);
    }

    public static void cooldown(ServerPlayer player, int ability, int ticks) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(ability);
        buf.writeVarInt(ticks);
        ServerPlayNetworking.send(player, COOLDOWN, buf);
    }

    /** Трансформацию видят сам игрок и все, кто рядом. */
    public static void transform(ServerPlayer player, int ability, int duration) {
        sendTransform(player, player, ability, duration);
        for (ServerPlayer watcher : PlayerLookup.tracking(player)) {
            if (watcher != player) sendTransform(watcher, player, ability, duration);
        }
    }

    private static void sendTransform(ServerPlayer to, ServerPlayer who, int ability, int duration) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(who.getId());
        buf.writeVarInt(ability);
        buf.writeVarInt(duration);
        ServerPlayNetworking.send(to, TRANSFORM, buf);
    }
}

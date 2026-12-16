package com.formmod.client;

import com.formmod.Ability;
import com.formmod.FormItem;
import com.formmod.net.Network;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ClientSetup implements ClientModInitializer {
    /** Порядок совпадает с Ability. */
    public static final KeyMapping[] KEYS = {
            key(Ability.BLADE, GLFW.GLFW_KEY_R),
            key(Ability.GOLEM, GLFW.GLFW_KEY_G),
            key(Ability.CANNON, GLFW.GLFW_KEY_V),
            key(Ability.VINE, GLFW.GLFW_KEY_B),
            key(Ability.VOID, GLFW.GLFW_KEY_Z)
    };

    private static KeyMapping key(Ability ability, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.formmod." + ability.id,
                InputConstants.Type.KEYSYM, code, "key.categories.formmod"));
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientSetup::tick);
        HudRenderCallback.EVENT.register((g, partialTick) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || !FormItem.isWearing(mc.player)) return;
            int y = mc.getWindow().getGuiScaledHeight() / 2 - 55;
            for (Ability a : Ability.values()) {
                int left = ClientState.cooldownLeft(a);
                g.fill(4, y, 150, y + 20, 0x90000000);
                g.fill(4, y, 7, y + 20, a.color);
                Component text = Component.literal("[")
                        .append(KEYS[a.ordinal()].getTranslatedKeyMessage())
                        .append("] ")
                        .append(Component.translatable("ability.formmod." + a.id));
                g.drawString(mc.font, text, 11, y + 3, left > 0 ? 0xFF888888 : 0xFFFFFFFF);
                int bar = 135 - 135 * left / a.cooldown;
                g.fill(11, y + 15, 11 + bar, y + 17, left > 0 ? 0xFF777777 : a.color);
                y += 22;
            }
        });
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerRenderer player) helper.register(new HandLayer(player));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.reset());

        ClientPlayNetworking.registerGlobalReceiver(Network.OPEN_GAME, (client, handler, buf, sender) -> {
            int token = buf.readInt(), game = buf.readVarInt(), ability = buf.readVarInt();
            client.execute(() -> ClientState.openGame(token, game, ability));
        });
        ClientPlayNetworking.registerGlobalReceiver(Network.TRANSFORM, (client, handler, buf, sender) -> {
            int entity = buf.readInt(), ability = buf.readVarInt(), duration = buf.readVarInt();
            client.execute(() -> ClientState.transform(entity, ability, duration));
        });
        ClientPlayNetworking.registerGlobalReceiver(Network.COOLDOWN, (client, handler, buf, sender) -> {
            int ability = buf.readVarInt(), length = buf.readVarInt();
            client.execute(() -> ClientState.cooldown(ability, length));
        });
    }

    private static void tick(Minecraft mc) {
        if (mc.isPaused()) return;
        ClientState.ticks++;
        for (int i = 0; i < KEYS.length; i++) {
            while (KEYS[i].consumeClick()) {
                if (mc.player != null && mc.screen == null && FormItem.isWearing(mc.player)) {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeVarInt(i);
                    ClientPlayNetworking.send(Network.REQUEST, buf);
                }
            }
        }
    }
}

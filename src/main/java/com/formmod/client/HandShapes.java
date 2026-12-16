package com.formmod.client;

import com.formmod.FormMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Пять форм руки из цветных кубов. Координаты в пикселях модели:
 * +Y идёт от плеча к кисти, плечо около y=-2, обычная кисть на y=10.
 */
public class HandShapes {
    private static final ResourceLocation WHITE = new ResourceLocation(FormMod.MODID, "textures/misc/white.png");
    private static final int GLOW = LightTexture.FULL_BRIGHT;

    public static void render(PoseStack pose, MultiBufferSource buffers, int light, ClientState.Active form) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        float t = form.age();
        float g = form.grow();
        switch (form.ability()) {
            case BLADE -> blade(pose, vc, light, t, g);
            case GOLEM -> golem(pose, vc, light, t, g);
            case CANNON -> cannon(pose, vc, light, t, g);
            case VINE -> vine(pose, vc, light, t, g);
            case VOID -> voidHand(pose, vc, light, t, g);
        }
    }

    private static void blade(PoseStack p, VertexConsumer vc, int light, float t, float g) {
        box(p, vc, light, 0, 2, 0, 4, 8, 4, 0xDDEBF5);
        box(p, vc, light, 0, 7, 0, 7, 2, 5, 0x2A6F97);
        float len = 18 * g;
        box(p, vc, GLOW, 0, 8 + len / 2, 0, 1.2F, len, 4, 0x5CE1FF);
        box(p, vc, GLOW, 0, 8 + len / 2, 0, 1.6F, len, 1, 0xFFFFFF);
        box(p, vc, GLOW, 0, 9 + len, 0, 1.2F, 2 * g, 2, 0xBDF4FF);
        for (int side = -1; side <= 1; side += 2) {
            box(p, vc, GLOW, 0, 4, side * 3, 1.5F, 6 * g, 1.5F, 0x8AEBFF);
        }
    }

    private static void golem(PoseStack p, VertexConsumer vc, int light, float t, float g) {
        float punch = t < 14 ? (float) Math.sin(t / 14 * Math.PI) * 5 : 0;
        float s = 4 + 7 * g;
        box(p, vc, light, 0, 1, 0, 5, 6, 5, 0x8C867C);
        box(p, vc, light, 0, 9 + punch, 0, s, s, s, 0xA8A195);
        for (int i = -1; i <= 1; i++) {
            box(p, vc, light, i * s / 3, 9 + punch + s / 2, -s / 4, s / 4, 2.5F, s / 3, 0x6F6A62);
        }
        box(p, vc, GLOW, 0, 9 + punch, -s / 2, 1, s * 0.8F, 0.4F, 0xFF9D2E);
        box(p, vc, GLOW, s / 2, 8 + punch, 0, 0.4F, 1, s * 0.7F, 0xFF9D2E);
        box(p, vc, light, -s / 2, 6 + punch, s / 4, 2, 3, 3, 0x5E7D3A);
    }

    private static void cannon(PoseStack p, VertexConsumer vc, int light, float t, float g) {
        float recoil = t < 10 ? (float) Math.sin(t / 10 * Math.PI) * 3 : 0;
        float pulse = 1 + (float) Math.sin(t * 0.5F) * 0.15F;
        p.pushPose();
        p.translate(0, -recoil, 0);
        box(p, vc, light, 0, 1, 0, 5, 6, 5, 0x3B3F46);
        box(p, vc, light, 0, 8, 0, 6 * g + 1, 8, 6 * g + 1, 0x50555E);
        box(p, vc, GLOW, 0, 6, 0, 7 * g * pulse, 1.5F, 7 * g * pulse, 0xFF5A1F);
        // дуло: четыре стенки вокруг светящегося ядра
        for (int side = -1; side <= 1; side += 2) {
            box(p, vc, light, side * 3.2F * g, 14, 0, 1.6F, 4 * g, 8 * g, 0x2B2E33);
            box(p, vc, light, 0, 14, side * 3.2F * g, 5 * g, 4 * g, 1.6F, 0x2B2E33);
        }
        box(p, vc, GLOW, 0, 13, 0, 3.5F * pulse * g, 2, 3.5F * pulse * g, 0xFFC93C);
        box(p, vc, light, 4.5F * g, 5, 0, 2, 7, 2, 0x8A5A2B);
        p.popPose();
    }

    private static void vine(PoseStack p, VertexConsumer vc, int light, float t, float g) {
        float x = 0, y = -1, z = 0;
        float step = 1.4F + 1.4F * g;
        for (int i = 0; i < 10; i++) {
            float size = 4.2F - i * 0.25F;
            x = (float) Math.sin(t * 0.3F + i * 0.7F) * i * 0.3F * g;
            z = (float) Math.cos(t * 0.25F + i * 0.6F) * i * 0.2F * g;
            y += step;
            box(p, vc, light, x, y, z, size, step + 0.6F, size, i % 2 == 0 ? 0x2F7D32 : 0x4CAF50);
            if (i % 3 == 1) box(p, vc, light, x + size, y, z, size, 0.6F, 2, 0x8BC34A);
        }
        float open = 2 + (float) Math.sin(t * 0.4F);
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI * 2 / 3;
            float cx = (float) Math.cos(a) * open, cz = (float) Math.sin(a) * open;
            box(p, vc, light, x + cx, y + 2, z + cz, 1.3F, 3.5F * g, 1.3F, 0x7CB342);
            box(p, vc, GLOW, x + cx * 0.6F, y + 4.5F * g, z + cz * 0.6F, 1, 2 * g, 1, 0xE53950);
        }
    }

    private static void voidHand(PoseStack p, VertexConsumer vc, int light, float t, float g) {
        box(p, vc, light, 0, 4, 0, 4, 12, 4, 0x150A26);
        box(p, vc, light, 0, 12, 0, 7 * g, 4, 3, 0x22103D);
        for (int i = 0; i < 4; i++) {
            float fx = (i - 1.5F) * 2 * g;
            float wave = (float) Math.sin(t * 0.3F + i) * 0.8F;
            box(p, vc, light, fx, 16, wave, 1.2F, 6 * g, 1.2F, 0x2E1455);
            box(p, vc, GLOW, fx, 16 + 4 * g, wave, 0.8F, 3 * g, 0.8F, 0xD68BFF);
        }
        for (int i = 0; i < 5; i++) {
            box(p, vc, GLOW, 0, i * 2.5F, -2.1F, 2 - i % 2, 1, 0.3F, 0xB45CFF);
        }
        // осколки на орбите и ядро над ладонью
        for (int i = 0; i < 6; i++) {
            p.pushPose();
            p.mulPose(Axis.YP.rotationDegrees(t * 9 + i * 60));
            box(p, vc, GLOW, 7 * g, 3 + i * 2, 0, 1.5F, 1.5F, 1.5F, 0x9B30FF);
            p.popPose();
        }
        p.pushPose();
        p.translate(0, 23 / 16F, 0);
        p.mulPose(Axis.XP.rotationDegrees(t * 11));
        p.mulPose(Axis.ZP.rotationDegrees(t * 7));
        box(p, vc, GLOW, 0, 0, 0, 4 * g, 4 * g, 4 * g, 0x08000F);
        box(p, vc, GLOW, 0, 0, 0, 5.5F * g, 0.5F, 5.5F * g, 0xE0AAFF);
        p.popPose();
    }

    /** Куб по центру и размеру в пикселях. */
    private static void box(PoseStack p, VertexConsumer vc, int light, float cx, float cy, float cz,
                            float w, float h, float d, int rgb) {
        float x0 = (cx - w / 2) / 16, x1 = (cx + w / 2) / 16;
        float y0 = (cy - h / 2) / 16, y1 = (cy + h / 2) / 16;
        float z0 = (cz - d / 2) / 16, z1 = (cz + d / 2) / 16;
        face(p, vc, light, rgb, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        face(p, vc, light, rgb, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        face(p, vc, light, rgb, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
        face(p, vc, light, rgb, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        face(p, vc, light, rgb, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        face(p, vc, light, rgb, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
    }

    private static void face(PoseStack p, VertexConsumer vc, int light, int rgb,
                             float nx, float ny, float nz, float... v) {
        Matrix4f m = p.last().pose();
        Matrix3f n = p.last().normal();
        for (int i = 0; i < 12; i += 3) {
            vc.vertex(m, v[i], v[i + 1], v[i + 2])
                    .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255)
                    .uv(0.5F, 0.5F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(light)
                    .normal(n, nx, ny, nz)
                    .endVertex();
        }
    }
}

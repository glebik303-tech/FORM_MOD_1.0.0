package com.formmod.mixin;

import com.formmod.client.ClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Прячет рукав брони на трансформированной руке. */
@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {
    @Inject(method = "renderArmorPiece", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void formmod$hideSleeve(PoseStack pose, MultiBufferSource buffers, LivingEntity entity,
                                    EquipmentSlot slot, int light, HumanoidModel<?> model, CallbackInfo ci) {
        if (entity instanceof Player player && ClientState.active(player, 0) != null) {
            if (player.getMainArm() == HumanoidArm.RIGHT) model.rightArm.visible = false;
            else model.leftArm.visible = false;
        }
    }
}

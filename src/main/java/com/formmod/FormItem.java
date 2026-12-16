package com.formmod;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;

/** Надевается в слот нагрудника. */
public class FormItem extends ArmorItem {
    public FormItem() {
        super(new Material(), ArmorItem.Type.CHESTPLATE,
                new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    public static boolean isWearing(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof FormItem;
    }

    private static class Material implements ArmorMaterial {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 600; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return 8; }
        @Override public int getEnchantmentValue() { return 18; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.AMETHYST_SHARD); }
        @Override public String getName() { return FormMod.MODID + "_form"; }
        @Override public float getToughness() { return 2.0F; }
        @Override public float getKnockbackResistance() { return 0.1F; }
    }
}

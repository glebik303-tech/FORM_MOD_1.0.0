package com.formmod;

import com.formmod.net.Network;
import com.formmod.server.ServerLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class FormMod implements ModInitializer {
    public static final String MODID = "formmod";
    public static final Item FORM = new FormItem();

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MODID, "form"), FORM);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> entries.accept(FORM));
        Network.register();
        ServerLogic.register();
    }
}

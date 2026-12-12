package com.capoeira;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class CapoeiraMod implements ModInitializer {
	public static final String MOD_ID = "capoeira";

	public static Item BERIMBAU;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(AnimPayload.TYPE, AnimPayload.CODEC);

		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "berimbau"));
		BERIMBAU = Registry.register(BuiltInRegistries.ITEM, key,
				new BerimbauItem(new Item.Properties().setId(key).stacksTo(1)));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> output.accept(BERIMBAU));
	}
}

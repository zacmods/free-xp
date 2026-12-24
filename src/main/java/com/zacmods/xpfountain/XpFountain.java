package com.zacmods.xpfountain;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class XpFountain implements ModInitializer {
	public static final String MOD_ID = "xpfountain";

	public static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("xp_fountain"));
	public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("xp_fountain"));

	public static Block XP_FOUNTAIN;
	public static Item XP_FOUNTAIN_ITEM;

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		XP_FOUNTAIN = Registry.register(BuiltInRegistries.BLOCK, BLOCK_KEY, new XpFountainBlock(BlockBehaviour.Properties.of()
				.setId(BLOCK_KEY)
				.strength(3.5F, 6.0F)
				.sound(SoundType.STONE)
				.requiresCorrectToolForDrops()
				.lightLevel(XpFountainBlock::lightLevel)));

		XP_FOUNTAIN_ITEM = Registry.register(BuiltInRegistries.ITEM, ITEM_KEY, new BlockItem(XP_FOUNTAIN, new Item.Properties()
				.setId(ITEM_KEY)));

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(XP_FOUNTAIN_ITEM));
	}
}

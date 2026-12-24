package com.zacmods.xpfountain;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(XpFountain.MOD_ID)
public final class XpFountain {
	public static final String MOD_ID = "xpfountain";

	private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "xp_fountain");
	private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ID);
	private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, ID);

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);

	public static final DeferredHolder<Block, XpFountainBlock> XP_FOUNTAIN = BLOCKS.register("xp_fountain",
			() -> new XpFountainBlock(BlockBehaviour.Properties.of()
					.setId(BLOCK_KEY)
					.strength(3.5F, 6.0F)
					.sound(SoundType.STONE)
					.requiresCorrectToolForDrops()
					.lightLevel(XpFountainBlock::lightLevel)));

	public static final DeferredHolder<Item, BlockItem> XP_FOUNTAIN_ITEM = ITEMS.register("xp_fountain",
			() -> new BlockItem(XP_FOUNTAIN.get(), new Item.Properties().setId(ITEM_KEY)));

	public XpFountain(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener(XpFountain::addToCreativeTab);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
			event.accept(XP_FOUNTAIN_ITEM.get());
		}
	}
}

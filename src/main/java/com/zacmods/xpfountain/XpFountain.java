package com.zacmods.xpfountain;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(XpFountain.MOD_ID)
public final class XpFountain {
	public static final String MOD_ID = "xpfountain";

	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

	public static final DeferredBlock<XpFountainBlock> XP_FOUNTAIN = BLOCKS.registerBlock("xp_fountain", XpFountainBlock::new,
			properties -> properties
					.strength(3.5F, 6.0F)
					.sound(BlockSoundSets.STONE)
					.requiresCorrectToolForDrops()
					.lightLevel(XpFountainBlock::lightLevel));

	public static final DeferredItem<BlockItem> XP_FOUNTAIN_ITEM = ITEMS.registerSimpleBlockItem(XP_FOUNTAIN);

	public XpFountain(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener(XpFountain::addToCreativeTab);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
			event.accept(XP_FOUNTAIN_ITEM);
		}
	}
}

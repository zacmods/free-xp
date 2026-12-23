package com.zacmods.xpfountain;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(XpFountain.MOD_ID)
public final class XpFountain {
	public static final String MOD_ID = "xpfountain";

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

	public static final RegistryObject<XpFountainBlock> XP_FOUNTAIN = BLOCKS.register("xp_fountain",
			() -> new XpFountainBlock(BlockBehaviour.Properties.of()
					.setId(BLOCKS.key("xp_fountain"))
					.strength(3.5F, 6.0F)
					.sound(BlockSoundSets.STONE)
					.requiresCorrectToolForDrops()
					.lightLevel(XpFountainBlock::lightLevel)));

	public static final RegistryObject<BlockItem> XP_FOUNTAIN_ITEM = ITEMS.register("xp_fountain",
			() -> new BlockItem(XP_FOUNTAIN.get(), new Item.Properties()
					.setId(ITEMS.key("xp_fountain"))
					.useBlockDescriptionPrefix()));

	public XpFountain(FMLJavaModLoadingContext context) {
		BLOCKS.register(context.getModBusGroup());
		ITEMS.register(context.getModBusGroup());
		BuildCreativeModeTabContentsEvent.BUS.addListener(XpFountain::addToCreativeTab);
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
			event.accept(XP_FOUNTAIN_ITEM);
		}
	}
}

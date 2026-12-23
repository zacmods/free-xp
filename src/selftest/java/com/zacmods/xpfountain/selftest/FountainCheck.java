package com.zacmods.xpfountain.selftest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.zacmods.xpfountain.XpFountain;
import com.zacmods.xpfountain.XpFountainBlock;

/**
 * Places a fountain in a real world, switches it on and off, and checks the XP. Runs by itself on a
 * dedicated server, and in front of the player in a real game window.
 */
@Mod("xpfountain_selftest")
public class FountainCheck {
	private static final Logger LOGGER = LoggerFactory.getLogger("selftest");
	private static final boolean CLIENT = FMLEnvironment.dist.isClient();

	private volatile ServerPlayer player;
	private ServerLevel level;
	private BlockPos pos;
	private int ticks;
	private int failures;
	private int xpWhenOff;

	public FountainCheck() {
		if (CLIENT) {
			new WorldOpener();
			PlayerEvent.PlayerLoggedInEvent.BUS.addListener(this::onJoin);
		}

		TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTick);
	}

	private void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer joined) {
			player = joined;
		}
	}

	private void onServerTick(TickEvent.ServerTickEvent.Post event) {
		if (CLIENT && player == null) {
			return;
		}

		try {
			step(event.server(), ++ticks);
		} catch (Throwable t) {
			LOGGER.error("SELFTEST FAIL: crashed", t);
			failures++;
			done();
		}
	}

	private void step(MinecraftServer server, int tick) {
		if (tick == 1) {
			level = CLIENT ? player.level() : server.overworld();
			pos = CLIENT ? player.blockPosition().above().relative(player.getDirection(), 3) : new BlockPos(8, 150, 8);
			level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
			level.getChunk(pos);
		} else if (tick == 100) {
			check("recipe loaded", server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE,
					Identifier.fromNamespaceAndPath(XpFountain.MOD_ID, "xp_fountain"))).isPresent());
			check("item belongs to the block", new ItemStack(XpFountain.XP_FOUNTAIN.get()).is(XpFountain.XP_FOUNTAIN_ITEM.get()));
			Direction front = CLIENT ? player.getDirection().getOpposite() : Direction.NORTH;
			level.setBlockAndUpdate(pos, XpFountain.XP_FOUNTAIN.get().defaultBlockState().setValue(XpFountainBlock.FACING, front));
			check("starts switched off", !on());
		} else if (tick == 140) {
			check("no XP without a signal", xp() == 0);
			level.setBlockAndUpdate(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
			check("a signal switches it on", on());
		} else if (tick == 240) {
			// Two orbs a second for five seconds, 3 to 11 points each.
			check("gives XP while on (" + xp() + " points)", xp() >= 24 && xp() <= 121);
			level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
			check("switches off without a signal", !on());
			xpWhenOff = xp();
		} else if (tick == 300) {
			check("no more XP once off", xp() <= xpWhenOff);
			// Leave it running for the picture.
			level.setBlockAndUpdate(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
		} else if (tick == 320) {
			var drops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(pos), level, pos, null, null, pickaxe());
			check("drops itself with a pickaxe", drops.size() == 1 && drops.getFirst().is(XpFountain.XP_FOUNTAIN_ITEM.get()));
			check("needs a pickaxe", pickaxe().isCorrectToolForDrops(level.getBlockState(pos)));
			done();
		}
	}

	private static ItemStack pickaxe() {
		return new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
	}

	private boolean on() {
		BlockState state = level.getBlockState(pos);
		return state.is(XpFountain.XP_FOUNTAIN.get()) && state.getValue(XpFountainBlock.POWERED);
	}

	/** XP lying around, plus what the player already picked up. */
	private int xp() {
		int loose = level.getEntitiesOfClass(ExperienceOrb.class, new AABB(pos).inflate(8, 200, 8)).stream()
				.mapToInt(FountainCheck::points).sum();
		return loose + (player == null ? 0 : player.totalExperience);
	}

	/** An orb holds a value and how many merged orbs it stands for; only the saved data has both. */
	private static int points(ExperienceOrb orb) {
		var out = net.minecraft.world.level.storage.TagValueOutput.createWithoutContext(net.minecraft.util.ProblemReporter.DISCARDING);
		orb.saveWithoutId(out);
		var tag = out.buildResult();
		return tag.getIntOr("Value", 0) * Math.max(1, tag.getIntOr("Count", 1));
	}

	private void done() {
		ticks = Integer.MIN_VALUE / 2;

		if (CLIENT) {
			LOGGER.info(failures == 0 ? "CLIENT CHECK OK" : "CLIENT CHECK FAILED");
		} else {
			LOGGER.info(failures == 0 ? "SELFTEST PASSED" : "SELFTEST FAILED");
		}
	}

	private void check(String what, boolean ok) {
		if (ok) {
			LOGGER.info("SELFTEST ok: {}", what);
		} else {
			failures++;
			LOGGER.error("SELFTEST FAIL: {}", what);
		}
	}
}

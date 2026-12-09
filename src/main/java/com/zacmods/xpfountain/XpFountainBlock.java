package com.zacmods.xpfountain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;

/**
 * The XP Fountain: a box that never needs filling. While it gets a redstone signal
 * (a lever, a redstone torch, a block of redstone, a button press...) it pops out
 * experience orbs from its front face. With no signal it does nothing.
 */
public class XpFountainBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	/** Ticks between orbs while powered: 10 ticks = 2 orbs a second. */
	public static final int INTERVAL_TICKS = 10;

	private static final int UPDATE_CLIENTS = 2;
	private static final Identifier DISPENSE_SOUND = Identifier.withDefaultNamespace("block.dispenser.dispense");

	public XpFountainBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(POWERED, false));
	}

	/** Light given off: a soft glow while running, none while off. */
	public static int lightLevel(BlockState state) {
		return state.getValue(POWERED) ? 7 : 0;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, POWERED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		// Like a dispenser: the front faces the player who placed it.
		return this.defaultBlockState()
				.setValue(FACING, context.getNearestLookingDirection().getOpposite())
				.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide() && !oldState.is(state.getBlock()) && state.getValue(POWERED)) {
			level.scheduleTick(pos, this, 1);
		}
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean movedByPiston) {
		if (level.isClientSide()) {
			return;
		}
		boolean powered = level.hasNeighborSignal(pos);
		if (powered != state.getValue(POWERED)) {
			level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_CLIENTS);
			if (powered) {
				// A tick that is already waiting isn't doubled, so flicking the lever can't speed it up.
				level.scheduleTick(pos, this, 1);
			}
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(POWERED)) {
			return;
		}
		if (!level.hasNeighborSignal(pos)) {
			// The signal went away without telling us (rare): switch off and stop.
			level.setBlock(pos, state.setValue(POWERED, false), UPDATE_CLIENTS);
			return;
		}
		dispense(level, pos, state.getValue(FACING), random);
		level.scheduleTick(pos, this, INTERVAL_TICKS);
	}

	private static void dispense(ServerLevel level, BlockPos pos, Direction facing, RandomSource random) {
		// Just outside the front face. An orb is half a block tall, so drop the point by a quarter
		// to centre it on the face.
		double x = pos.getX() + 0.5 + facing.getStepX() * 0.75;
		double y = pos.getY() + 0.5 + facing.getStepY() * 0.75 - 0.25;
		double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.75;

		// The same amount a Bottle o' Enchanting gives: 3 to 11 points.
		int amount = 3 + random.nextInt(5) + random.nextInt(5);

		// award() merges into orbs already lying there, so a fountain left running
		// doesn't pile up hundreds of orb entities.
		ExperienceOrb.award(level, new Vec3(x, y, z), amount);

		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.25, z, 3, 0.2, 0.2, 0.2, 0.0);
		BuiltInRegistries.SOUND_EVENT.getOptional(DISPENSE_SOUND).ifPresent(sound ->
				level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 0.25F, 1.6F + random.nextFloat() * 0.3F));
	}
}

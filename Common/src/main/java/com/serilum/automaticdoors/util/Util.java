package com.serilum.automaticdoors.util;

import com.serilum.automaticdoors.config.ConfigHandler;
import com.serilum.automaticdoors.events.DoorEvent;
import com.serilum.collective.functions.TaskFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public class Util {
	private static final List<BlockPos> runnables = new ArrayList<BlockPos>();
	
	public static Boolean isDoor(Block block) {
		if (block instanceof DoorBlock doorBlock) {
			if (isLockableDoor(doorBlock)) {
				return false;
			}

			if (!ConfigHandler.shouldOpenIronDoors) {
				String name = block.toString().toLowerCase();
				return !name.contains("iron");
			}
			return true;
		}
		return false;
	}

	public static boolean isFenceGate(Block block) {
		if (!ConfigHandler.shouldOpenFenceGates) {
			return false;
		}

		return block instanceof FenceGateBlock && !canBeLocked(block);
	}

	public static boolean canBeLocked(Block door) {
		return door instanceof EntityBlock;
	}

	public static boolean isLockableDoor(DoorBlock doorBlock) {
		return canBeLocked(doorBlock) && !doorBlock.type().canOpenByHand();
	}

	public static BlockPos getFeetPos(Level level, Player player) {
		if (!player.onGround()) {
			return player.blockPosition();
		}

		BlockPos standingOnPos = player.getOnPos();
		if (isLowerThanFullBlock(level, standingOnPos)) {
			return standingOnPos;
		}

		return standingOnPos.above();
	}

	public static boolean isLowerThanFullBlock(Level level, BlockPos pos) {
		double blockHeight = getBlockHeight(level, pos);
		return blockHeight > 0 && blockHeight < 1.0;
	}

	public static double getBlockHeight(Level level, BlockPos pos) {
		VoxelShape collisionShape = level.getBlockState(pos).getCollisionShape(level, pos);
		if (collisionShape.isEmpty()) {
			return 0;
		}

		return collisionShape.max(Direction.Axis.Y);
	}

	public static void openFenceGate(Level level, BlockPos pos, BlockState state, Player player) {
		if (state.getValue(FenceGateBlock.OPEN)) {
			return;
		}

		Direction walkingDirection = player.getDirection();
		if (state.getValue(FenceGateBlock.FACING) == walkingDirection.getOpposite()) {
			state = state.setValue(FenceGateBlock.FACING, walkingDirection);
		}

		level.setBlock(pos, state.setValue(FenceGateBlock.OPEN, true), 10);
		level.playSound(null, pos, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
		level.gameEvent(player, GameEvent.BLOCK_OPEN, pos);
	}

	public static void closeFenceGate(Level level, BlockPos pos, BlockState state) {
		if (!state.getValue(FenceGateBlock.OPEN)) {
			return;
		}

		level.setBlock(pos, state.setValue(FenceGateBlock.OPEN, false), 10);
		level.playSound(null, pos, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
		level.gameEvent(null, GameEvent.BLOCK_CLOSE, pos);
	}

	public static void delayDoorClose(Level level, BlockPos pos) {
		if (pos == null) {
			return;
		}
		
		if (runnables.contains(pos)) {
			return;
		}
		
		runnables.add(pos);
		if (!level.isClientSide()) {
			TaskFunctions.enqueueCollectiveServerTask(level.getServer(), () -> {
				if (!DoorEvent.toclosedoors.get(level).contains(pos) && !DoorEvent.newclosedoors.get(level).contains(pos)) {
					DoorEvent.newclosedoors.get(level).add(pos);
				}
				runnables.remove(pos);
			}, (ConfigHandler.doorOpenTime/1000)*20);
		}
	}
}

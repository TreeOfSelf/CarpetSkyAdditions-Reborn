package com.jsorrell.carpetskyadditions.helpers;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceCrystalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class IceCrystalSpreader {
    // Ice Crystals emit light level 4, so they never block their own spreading
    private static final int MAX_LIGHT = 4;
    private static final int MAX_DENSITY = 8;
    private static final float SPREAD_CHANCE = 0.15f;
    private static final int HORIZONTAL_RANGE = 4;
    private static final int VERTICAL_RANGE = 2;

    public static boolean canSpreadFrom(BlockState state, ServerLevel level, BlockPos pos) {
        if (!state.is(Blocks.ICE_CRYSTAL)) return false;
        Direction supportDirection = state.getValue(IceCrystalBlock.FACING).getOpposite();
        return level.getBlockState(pos.relative(supportDirection)).is(Blocks.PACKED_ICE) && isDarkEnough(level, pos);
    }

    private static boolean isDarkEnough(ServerLevel level, BlockPos pos) {
        // Ignore the time of day and weather, otherwise crystals would spread under the open sky at night
        return level.getRawBrightness(pos, 0) <= MAX_LIGHT;
    }

    private static boolean canSpreadTo(ServerLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos)
                && level.isEmptyBlock(pos)
                && isDarkEnough(level, pos)
                && getDensity(level, pos) < MAX_DENSITY;
    }

    private static int getDensity(ServerLevel level, BlockPos pos) {
        return (int) BlockPos.betweenClosedStream(-4, -2, -4, 4, 2, 4)
                .map(pos::offset)
                .filter(p -> level.getBlockState(p).is(Blocks.ICE_CRYSTAL))
                .count();
    }

    private static List<BlockState> getPlaceableStates(ServerLevel level, BlockPos pos) {
        return Direction.stream()
                .filter(facing ->
                        level.getBlockState(pos.relative(facing.getOpposite())).is(Blocks.PACKED_ICE))
                .map(facing -> Blocks.ICE_CRYSTAL.defaultBlockState().setValue(IceCrystalBlock.FACING, facing))
                .filter(state -> state.canSurvive(level, pos))
                .toList();
    }

    private static int binomialOffset(int range, RandomSource random) {
        int i = -range;
        for (int k = 0; k < range * 2; ++k) {
            if (random.nextBoolean()) {
                ++i;
            }
        }
        return i;
    }

    private static void placeNewCrystal(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, state);
        state.getSounds(level)
                .placeSound()
                .ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f));
        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z, 8, 0.25, 0.25, 0.25, 0.01);
    }

    public static void trySpread(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (SPREAD_CHANCE < random.nextFloat()) return;
        if (!canSpreadFrom(state, level, pos)) return;

        for (int i = 0; i < 3; i++) {
            int xOffset = binomialOffset(HORIZONTAL_RANGE, random);
            int yOffset = binomialOffset(VERTICAL_RANGE, random);
            int zOffset = binomialOffset(HORIZONTAL_RANGE, random);
            BlockPos tryPos = pos.offset(xOffset, yOffset, zOffset);
            if (!canSpreadTo(level, tryPos)) continue;
            List<BlockState> placeableStates = getPlaceableStates(level, tryPos);
            if (placeableStates.isEmpty()) continue;
            placeNewCrystal(level, tryPos, placeableStates.get(random.nextInt(placeableStates.size())));
            return;
        }
    }
}

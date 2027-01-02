package com.jsorrell.carpetskyadditions.helpers;

import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsCriteriaTriggers;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import com.jsorrell.carpetskyadditions.tags.SkyAdditionsBiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/**
 * A Dead Bush watered with a Water Bottle drips for a while and then grows into a Bush, or into a Red Shrub in the
 * biomes of {@link SkyAdditionsBiomeTags#DEAD_BUSH_BECOMES_RED_SHRUB}.
 *
 * <p>The dripping is a scheduled tick on the Dead Bush, so it is saved with the chunk. Vanilla never schedules ticks on
 * Dead Bushes, so a scheduled tick on one is always ours. Everything sent to clients is vanilla particles and sounds.
 */
public final class DeadBushRehydration {
    public static final int TICK_DELAY = 40;
    public static final int GROW_CHANCE = 40;
    private static final double TRIGGER_RANGE = 50;

    private DeadBushRehydration() {}

    public static Block targetBlock(ServerLevel level, BlockPos pos) {
        if (SkyAdditionsSettings.doDeadBushToRedShrub
                && level.getBiome(pos).is(SkyAdditionsBiomeTags.DEAD_BUSH_BECOMES_RED_SHRUB)) {
            return Blocks.RED_SHRUB;
        }
        return Blocks.BUSH;
    }

    public static boolean canGrow(ServerLevel level, BlockPos pos) {
        return targetBlock(level, pos).defaultBlockState().canSurvive(level, pos);
    }

    public static boolean isWatered(ServerLevel level, BlockPos pos) {
        return level.getBlockTicks().hasScheduledTick(pos, Blocks.DEAD_BUSH);
    }

    /** Starts the dripping. The caller has already checked {@link #canGrow} and emptied the bottle. */
    public static void water(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.SPLASH, center.x, center.y, center.z, 20, 0.3, 0.3, 0.3, 0.5);
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        level.scheduleTick(pos, Blocks.DEAD_BUSH, TICK_DELAY);
    }

    public static void refuse(ServerLevel level, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z, 5, 0.2, 0.2, 0.2, 0.01);
    }

    /** The scheduled tick of a watered Dead Bush. */
    public static void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!SkyAdditionsSettings.doDeadBushToBush) {
            return;
        }

        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.DRIPPING_WATER, center.x, center.y + 0.1, center.z, 4, 0.3, 0.2, 0.3, 0.0);

        if (!canGrow(level, pos)) {
            return;
        }

        if (random.nextInt(GROW_CHANCE) != 0) {
            level.scheduleTick(pos, Blocks.DEAD_BUSH, TICK_DELAY);
            return;
        }

        Block target = targetBlock(level, pos);
        BlockState newState = target.defaultBlockState();
        level.setBlock(pos, newState, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y, center.z, 15, 0.4, 0.3, 0.4, 0.0);

        double rangeSqr = TRIGGER_RANGE * TRIGGER_RANGE;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) <= rangeSqr) {
                if (target == Blocks.RED_SHRUB) {
                    SkyAdditionsCriteriaTriggers.DEAD_BUSH_TO_RED_SHRUB.trigger(player);
                } else {
                    SkyAdditionsCriteriaTriggers.DEAD_BUSH_TO_BUSH.trigger(player);
                }
            }
        }
    }
}

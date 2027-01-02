package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeadBushRehydration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DryVegetationBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Vanilla never schedules ticks on Dead Bushes, so every scheduled tick here comes from watering. */
@Mixin(DryVegetationBlock.class)
public abstract class DeadBushTickMixin extends VegetationBlock {
    protected DeadBushTickMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.is(Blocks.DEAD_BUSH)) {
            DeadBushRehydration.tick(state, level, pos, random);
        } else {
            super.tick(state, level, pos, random);
        }
    }
}

package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.IceCrystalSpreader;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AbstractCrystalClusterBlock;
import net.minecraft.world.level.block.IceCrystalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(IceCrystalBlock.class)
public abstract class IceCrystalBlockMixin extends AbstractCrystalClusterBlock {
    public IceCrystalBlockMixin(float height, float width, Properties properties) {
        super(height, width, properties);
    }

    // This is cached per block state at startup, so the rule can only be checked in randomTick
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!SkyAdditionsSettings.spreadingIceCrystals) return;
        IceCrystalSpreader.trySpread(state, level, pos, random);
    }
}

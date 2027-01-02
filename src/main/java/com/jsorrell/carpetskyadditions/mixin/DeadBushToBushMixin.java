package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeadBushRehydration;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PotionItem.class)
public class DeadBushToBushMixin {
    @ModifyReturnValue(method = "useOn", at = @At("TAIL"))
    private InteractionResult waterDeadBush(InteractionResult original, UseOnContext context) {
        if (!SkyAdditionsSettings.doDeadBushToBush
                || context.getClickedFace() == Direction.DOWN
                // The client keeps vanilla behaviour, so a modded client acts like a vanilla one.
                || !(context.getLevel() instanceof ServerLevel level)) {
            return original;
        }

        ItemStack itemStack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        if (!itemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)
                || !level.getBlockState(pos).is(Blocks.DEAD_BUSH)) {
            return original;
        }

        // Already watered: keep the bottle.
        if (DeadBushRehydration.isWatered(level, pos)) {
            return InteractionResult.FAIL;
        }

        // It could not grow here (e.g. on sand): keep the bottle, only show smoke.
        if (!DeadBushRehydration.canGrow(level, pos)) {
            DeadBushRehydration.refuse(level, pos);
            return InteractionResult.FAIL;
        }

        Player player = context.getPlayer();
        if (player != null) {
            player.setItemInHand(
                    context.getHand(),
                    ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
        }
        DeadBushRehydration.water(level, pos);
        return InteractionResult.SUCCESS;
    }
}

package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.WanderingTraderHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @ModifyExpressionValue(
            method = "addOffersFromTradeSet",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/trading/TradeSet;trades()Lnet/minecraft/core/HolderSet;"))
    private HolderSet<VillagerTrade> addSkyAdditionsTradesToPool(
            HolderSet<VillagerTrade> pool, @Local(argsOnly = true) ResourceKey<TradeSet> tradeSet) {
        return WanderingTraderHelper.addSkyAdditionsTrades(tradeSet, pool);
    }
}

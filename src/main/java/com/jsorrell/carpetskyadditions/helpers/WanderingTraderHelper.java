package com.jsorrell.carpetskyadditions.helpers;

import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;

public class WanderingTraderHelper {
    /**
     * Adds the enabled SkyAdditions trades to the pool a trade set picks from.
     * The number of trades picked is unchanged, so these compete with the vanilla trades.
     */
    public static HolderSet<VillagerTrade> addSkyAdditionsTrades(
            ResourceKey<TradeSet> tradeSet, HolderSet<VillagerTrade> pool) {
        if (SkyAdditionsSettings.tallFlowersFromWanderingTrader && tradeSet == TradeSets.WANDERING_TRADER_COMMON) {
            return extend(
                    pool,
                    List.of(
                            tallFlower(Items.SUNFLOWER),
                            tallFlower(Items.LILAC),
                            tallFlower(Items.ROSE_BUSH),
                            tallFlower(Items.PEONY)));
        }
        if (SkyAdditionsSettings.lavaFromWanderingTrader && tradeSet == TradeSets.WANDERING_TRADER_UNCOMMON) {
            return extend(pool, List.of(lavaBucket()));
        }
        return pool;
    }

    private static HolderSet<VillagerTrade> extend(HolderSet<VillagerTrade> pool, List<VillagerTrade> trades) {
        return HolderSet.direct(
                Stream.concat(pool.stream(), trades.stream().map(Holder::direct)).toList());
    }

    private static VillagerTrade tallFlower(Item flower) {
        return VillagerTrade.builder(new TradeCost(Items.EMERALD, 1), new ItemStackTemplate(flower), 12, 1, 0.05f)
                .build();
    }

    private static VillagerTrade lavaBucket() {
        return VillagerTrade.builder(
                        new TradeCost(Items.BUCKET, 1),
                        new TradeCost(Items.EMERALD, 16),
                        new ItemStackTemplate(Items.LAVA_BUCKET),
                        1,
                        1,
                        0.05f)
                .build();
    }
}

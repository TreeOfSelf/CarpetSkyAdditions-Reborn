package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.TraderCamelHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import java.util.List;
import java.util.Optional;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WanderingTraderData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(WanderingTraderSpawner.class)
public abstract class WanderingTraderSpawnerMixin {
    @Unique
    private int currentSpawnTimer;

    @Unique
    private ServerPlayer forcedPlayer;

    @Shadow
    private int tickDelay;

    @Shadow
    @Final
    private RandomSource random;

    @Shadow
    protected abstract boolean spawn(ServerLevel level);

    @Shadow
    private WanderingTraderData getTraderData() {
        throw new AssertionError();
    }

    @Unique
    private boolean usesDefaultSettings() {
        return SkyAdditionsSettings.wanderingTraderSpawnRate == 24000
            && SkyAdditionsSettings.maxWanderingTraderSpawnChance == 0.075;
    }

    @Unique
    private boolean hasEnoughSpace(BlockGetter level, BlockPos pos) {
        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 2, 1))) {
            if (!level.getBlockState(blockPos)
                .getCollisionShape(level, blockPos)
                .isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Inject(method = "spawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/wanderingtrader/WanderingTraderSpawner;hasEnoughSpace(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"), cancellable = true)
    private void spawnTrader(
        ServerLevel serverLevel,
        CallbackInfoReturnable<Boolean> cir,
        @Local Player player,
        @Local(ordinal = 0) BlockPos playerPos,
        @Local PoiManager poiManager,
        @Local Optional<BlockPos> optional,
        @Local(ordinal = 1) BlockPos playerOrMeetingPos,
        @Local(ordinal = 2) BlockPos spawnPos) {
        if (!TraderCamelHelper.tradersRideCamelsAt(serverLevel, spawnPos)) {
            return;
        }

        if (hasEnoughSpace(serverLevel, spawnPos)) {
            if (serverLevel.getBiome(spawnPos).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
                cir.setReturnValue(false);
                return;
            }

            Camel traderCamel = EntityTypes.CAMEL.spawn(serverLevel, spawnPos, EntitySpawnReason.EVENT);
            if (traderCamel != null) {
                WanderingTrader wanderingTrader = EntityTypes.WANDERING_TRADER.create(serverLevel, EntitySpawnReason.EVENT);
                if (wanderingTrader != null) {
                    wanderingTrader.setDespawnDelay(48000);

                    traderCamel.equipItemIfPossible(serverLevel, Items.SADDLE.getDefaultInstance());
                    wanderingTrader.setPos(traderCamel.getX(), traderCamel.getY(), traderCamel.getZ());
                    wanderingTrader.setYRot(traderCamel.getYRot());
                    wanderingTrader.setXRot(0.0F);
                    wanderingTrader.startRiding(traderCamel);
                    wanderingTrader.setWanderTarget(playerOrMeetingPos);
                    wanderingTrader.setHomeTo(playerOrMeetingPos, 16);
                    serverLevel.addFreshEntity(wanderingTrader);
                    cir.setReturnValue(true);
                    return;
                }
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void tick(ServerLevel level, boolean spawnEnemies, CallbackInfo ci) {
        if (usesDefaultSettings()) {
            return;
        }

        ci.cancel();

        if (!level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)) {
            return;
        }

        WanderingTraderData data = getTraderData();
        int spawnDelay = data.spawnDelay();

        if (SkyAdditionsSettings.wanderingTraderSpawnRate < spawnDelay) {
            spawnDelay = SkyAdditionsSettings.wanderingTraderSpawnRate;
            data.setSpawnDelay(spawnDelay);
            currentSpawnTimer = Math.min(1200, spawnDelay);
            tickDelay = currentSpawnTimer;
        }

        if (--tickDelay > 0) {
            return;
        }

        spawnDelay -= currentSpawnTimer;
        boolean trySpawn = spawnDelay <= 0;

        spawnDelay = trySpawn ? SkyAdditionsSettings.wanderingTraderSpawnRate : spawnDelay;
        currentSpawnTimer = Math.min(1200, spawnDelay);
        tickDelay = currentSpawnTimer;

        data.setSpawnDelay(spawnDelay);

        if (!trySpawn || !level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }

        // Every player gets their own roll, so a busy server doesn't dilute everyone's odds.
        for (ServerPlayer player : List.copyOf(level.players())) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (random.nextDouble() >= SkyAdditionsSettings.maxWanderingTraderSpawnChance) {
                continue;
            }
            if (!level.getEntitiesOfClass(WanderingTrader.class, player.getBoundingBox().inflate(48)).isEmpty()) {
                continue;
            }
            forcedPlayer = player;
            try {
                spawn(level);
            } finally {
                forcedPlayer = null;
            }
        }
    }

    @WrapOperation(method = "spawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getRandomPlayer()Lnet/minecraft/server/level/ServerPlayer;"))
    private ServerPlayer useForcedPlayer(ServerLevel level, Operation<ServerPlayer> original) {
        return forcedPlayer != null ? forcedPlayer : original.call(level);
    }

    // The per-player roll above is the whole chance; skip vanilla's extra 1 in 10.
    @WrapOperation(method = "spawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int skipVanillaTenthRoll(RandomSource random, int bound, Operation<Integer> original) {
        return forcedPlayer != null ? 0 : original.call(random, bound);
    }
}

package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.SkyAdditionsLootInjection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableServerRegistries.class)
public abstract class ReloadableServerRegistriesMixin {
    // Record which inject loot tables exist before the loot tables (and Fabric's MODIFY event) are loaded
    @Inject(method = "reload", at = @At("HEAD"))
    private static void collectInjectLootTables(
            LayeredRegistryAccess<RegistryLayer> contextLayers,
            List<Registry.PendingTags<?>> updatedContextTags,
            ResourceManager resourceManager,
            Executor backgroundExecutor,
            CallbackInfoReturnable<CompletableFuture<ReloadableServerRegistries.LoadResult>> cir) {
        SkyAdditionsLootInjection.collectInjectTables(resourceManager);
    }
}

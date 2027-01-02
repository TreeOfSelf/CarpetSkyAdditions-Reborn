package com.jsorrell.carpetskyadditions;

import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

/**
 * Adds the More Mob Heads drops (skyblock_mmh) to vanilla loot tables without overwriting them.
 *
 * <p>For every {@code minecraft:<path>} loot table, if {@code more_mob_heads:inject/<path>} exists, a pool referencing
 * it is appended. This is done whatever the table's source: the skyblock data pack overwrites some of these tables
 * (e.g. spider and creeper), and the heads must still be added to its versions.
 */
public final class SkyAdditionsLootInjection {
    private static final String INJECT_NAMESPACE = "more_mob_heads";
    private static final String INJECT_PREFIX = "inject/";
    private static final FileToIdConverter LOOT_TABLE_LISTER = FileToIdConverter.registry(Registries.LOOT_TABLE);

    /**
     * Inject tables present in the data being loaded. Filled from the resource manager before loot tables are parsed
     * (see ReloadableServerRegistriesMixin), because the loot table registry is still being built while
     * {@link LootTableEvents#MODIFY} runs and cannot tell whether a table exists.
     */
    private static volatile Set<Identifier> injectTables = Set.of();

    private SkyAdditionsLootInjection() {}

    public static void collectInjectTables(ResourceManager resourceManager) {
        injectTables = LOOT_TABLE_LISTER.listMatchingResources(resourceManager).keySet().stream()
                .map(LOOT_TABLE_LISTER::fileToId)
                .filter(id -> INJECT_NAMESPACE.equals(id.getNamespace()) && id.getPath().startsWith(INJECT_PREFIX))
                .collect(Collectors.toUnmodifiableSet());
    }

    public static void register() {
        // Deliberately no check of the LootTableSource: tables replaced by a data pack (DATA_PACK, REPLACED, MOD)
        // get the heads too.
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            Identifier id = key.identifier();
            if (!Identifier.DEFAULT_NAMESPACE.equals(id.getNamespace())) return;

            Identifier injectId = Identifier.fromNamespaceAndPath(INJECT_NAMESPACE, INJECT_PREFIX + id.getPath());
            if (!injectTables.contains(injectId)) return;

            ResourceKey<LootTable> injectKey = ResourceKey.create(Registries.LOOT_TABLE, injectId);
            tableBuilder.withPool(
                    LootPool.lootPool().add(NestedLootTable.lootTableReference(registries.getOrThrow(injectKey))));
        });
    }
}

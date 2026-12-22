package com.jsorrell.carpetskyadditions.advancements.predicates;

import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsLocationPredicate;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record SkyAdditionsLocationCheck(Optional<SkyAdditionsLocationPredicate> predicate, BlockPos offset)
    implements LootItemCondition.ContextUser {
    private static final MapCodec<BlockPos> OFFSET_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("offsetX", 0).forGetter(Vec3i::getX),
            Codec.INT.optionalFieldOf("offsetY", 0).forGetter(Vec3i::getY),
            Codec.INT.optionalFieldOf("offsetZ", 0).forGetter(Vec3i::getZ))
        .apply(instance, BlockPos::new));
    public static final MapCodec<SkyAdditionsLocationCheck> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance.group(
                SkyAdditionsLocationPredicate.CODEC
                    .optionalFieldOf("predicate")
                    .forGetter(SkyAdditionsLocationCheck::predicate),
                OFFSET_CODEC.forGetter(SkyAdditionsLocationCheck::offset))
            .apply(instance, SkyAdditionsLocationCheck::new));

    @Override
    public @NotNull MapCodec<SkyAdditionsLocationCheck> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {}

    public boolean test(LootContext lootContext) {
        Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        return predicate.isEmpty() || predicate
            .get()
            .matches(
                lootContext.getLevel(),
                origin.x() + offset.getX(),
                origin.y() + offset.getY(),
                origin.z() + offset.getZ());
    }
}

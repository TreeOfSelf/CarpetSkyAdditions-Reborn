package com.jsorrell.carpetskyadditions.advancements.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;
import java.util.Set;

import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record SkyAdditionsLootItemEntityPropertyCondition(Optional<EntityPredicate> predicate, LootContext.EntityTarget entityTarget) implements LootItemCondition.ContextUser {

   public static final MapCodec<SkyAdditionsLootItemEntityPropertyCondition> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(
					Codec.optionalField("predicate",EntityPredicate.CODEC, false ).forGetter(SkyAdditionsLootItemEntityPropertyCondition::predicate),
					LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(SkyAdditionsLootItemEntityPropertyCondition::entityTarget)
				)
				.apply(instance, SkyAdditionsLootItemEntityPropertyCondition::new)
	);

    @Override
    public @NotNull MapCodec<SkyAdditionsLootItemEntityPropertyCondition> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY, LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {}

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);
        return this.predicate.isPresent() && this.predicate.get().matches(lootContext.getLevel(), origin, entity);
    }

	public static LootItemCondition.Builder hasProperties(LootContext.EntityTarget target, EntityPredicate.Builder predicateBuilder) {
		return () -> new SkyAdditionsLootItemEntityPropertyCondition(Optional.of(predicateBuilder.build()), target);
	}


}

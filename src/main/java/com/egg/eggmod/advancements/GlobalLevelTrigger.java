package com.egg.eggmod.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class GlobalLevelTrigger extends SimpleCriterionTrigger<GlobalLevelTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, int currentLevel) {
        this.trigger(player, instance -> instance.matches(currentLevel));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, int minLevel) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.INT.fieldOf("level").forGetter(TriggerInstance::minLevel) // В JSON поле называется "level"
        ).apply(instance, TriggerInstance::new));

        public boolean matches(int currentLevel) {
            return currentLevel >= this.minLevel;
        }
    }
}

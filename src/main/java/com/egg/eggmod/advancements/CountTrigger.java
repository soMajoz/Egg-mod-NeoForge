package com.egg.eggmod.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

public class CountTrigger extends SimpleCriterionTrigger<CountTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, int currentCount) {
        this.trigger(player, instance -> instance.matches(currentCount));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, int minCount) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.INT.fieldOf("count").forGetter(TriggerInstance::minCount)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(int currentCount) {
            return currentCount >= this.minCount;
        }
    }
}

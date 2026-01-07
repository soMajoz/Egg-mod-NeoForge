package com.egg.eggmod.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

/**
 * Триггер для проверки наличия конкретного набора музыкальных дисков.
 * Используется для достижений типа "Классическая коллекция", "Современная коллекция" и т.д.
 */
public class MusicDiscSetTrigger extends SimpleCriterionTrigger<MusicDiscSetTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, TriggerInstance::matches);
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, String setType) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("setType").forGetter(TriggerInstance::setType)
        ).apply(instance, TriggerInstance::new));

        public boolean matches() {
            return true; // Проверка выполняется в коде, который вызывает триггер
        }
    }
}











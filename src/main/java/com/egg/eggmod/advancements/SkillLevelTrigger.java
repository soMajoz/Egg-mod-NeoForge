package com.egg.eggmod.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

public class SkillLevelTrigger extends SimpleCriterionTrigger<SkillLevelTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String skillName, int currentLevel) {
        this.trigger(player, instance -> instance.matches(skillName, currentLevel));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, String skill, int minLevel) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("skill").forGetter(TriggerInstance::skill),
                Codec.INT.fieldOf("level").forGetter(TriggerInstance::minLevel)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(String skillName, int currentLevel) {
            return this.skill.equals(skillName) && currentLevel >= this.minLevel;
        }
    }
}

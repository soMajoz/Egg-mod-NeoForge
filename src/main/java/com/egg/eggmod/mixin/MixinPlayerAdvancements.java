package com.egg.eggmod.mixin;

import net.minecraft.advancements.*;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;

@Mixin(PlayerAdvancements.class)
public abstract class MixinPlayerAdvancements {

    @Shadow private ServerPlayer player;
    @Shadow private Set<AdvancementHolder> visible;
    @Shadow private Set<AdvancementHolder> progressChanged;
    @Shadow private Set<AdvancementNode> rootsToUpdate;
    @Shadow private PlayerList playerList;
    @Shadow public abstract AdvancementProgress getOrStartProgress(AdvancementHolder advancement);
    @Shadow protected abstract void unregisterListeners(AdvancementHolder advancement);
    @Shadow protected abstract void markForVisibilityUpdate(AdvancementHolder advancement);

    /**
     * @author Egg
     * @reason Удаление оповещения в чат.
     * Мы используем Overwrite, так как Redirect в лямбду не находит таргет из-за особенностей компиляции.
     */
    @Overwrite
    public boolean award(AdvancementHolder advancement, String criterionKey) {
        // Проверка на фейкового игрока
        if (this.player instanceof FakePlayer) {
            return false;
        } else {
            boolean flag = false;
            AdvancementProgress advancementprogress = this.getOrStartProgress(advancement);
            boolean wasDone = advancementprogress.isDone();

            // Выдаем прогресс
            if (advancementprogress.grantProgress(criterionKey)) {
                this.unregisterListeners(advancement);
                this.progressChanged.add(advancement);
                flag = true;

                // Хук NeoForge: Прогресс получен
                EventHooks.onAdvancementProgressedEvent(this.player, advancement, advancementprogress, criterionKey, AdvancementEvent.AdvancementProgressEvent.ProgressType.GRANT);

                // Если достижение только что выполнено целиком
                if (!wasDone && advancementprogress.isDone()) {
                    // Выдаем награды (опыт, лут)
                    advancement.value().rewards().grant(this.player);

                    // --- МОДИФИЦИРОВАННАЯ ЛОГИКА ---
                    advancement.value().display().ifPresent((display) -> {
                        // ЗДЕСЬ БЫЛ КОД ОТПРАВКИ СООБЩЕНИЯ В ЧАТ.
                        // МЫ ЕГО УДАЛИЛИ.

                        // Хук NeoForge: Достижение получено (ВАЖНО ДЛЯ ВАШЕГО МОДА)
                        EventHooks.onAdvancementEarnedEvent(this.player, advancement);
                    });
                    // --- КОНЕЦ ---
                }
            }

            // Обновляем видимость (дерево достижений)
            if (!wasDone && advancementprogress.isDone()) {
                this.markForVisibilityUpdate(advancement);
            }

            return flag;
        }
    }
}

package com.egg.eggmod.advancements;

import com.egg.eggmod.Eggaddons;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EggCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, Eggaddons.MODID);

    // --- 1. Простые триггеры (без условий) ---
    // JSON: { "trigger": "eggaddons:shop_purchase" }
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> SHOP_PURCHASE =
            TRIGGERS.register("shop_purchase", BasicTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> CREATE_TRADE_HOUSE =
            TRIGGERS.register("create_trade_house", BasicTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> BORDER_EXPANSION =
            TRIGGERS.register("border_expansion", BasicTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> USE_BLESSING_TABLE =
            TRIGGERS.register("use_blessing_table", BasicTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> ALL_UNIQUE_ITEMS =
            TRIGGERS.register("all_unique_items_collected", BasicTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BasicTrigger> ALL_MUSIC_DISCS =
            TRIGGERS.register("all_music_discs_collected", BasicTrigger::new);

    // --- 2. Триггеры "Уровень" (поле "level") ---
    // JSON: { "trigger": "...", "conditions": { "level": 5 } }
    public static final DeferredHolder<CriterionTrigger<?>, LevelTrigger> GLOBAL_LEVEL =
            TRIGGERS.register("global_level_reached", LevelTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, LevelTrigger> BESTIARY_LEVEL =
            TRIGGERS.register("bestiary_level_reached", LevelTrigger::new);

    // --- 3. Триггеры "Счетчик" (поле "count") ---
    // JSON: { "trigger": "...", "conditions": { "count": 10 } }
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> UNIQUE_MOBS =
            TRIGGERS.register("unique_mobs_killed", CountTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> CREATE_CLAIM =
            TRIGGERS.register("create_claim", CountTrigger::new);
    // Регистрируем два ID для одного класса, чтобы поддержать оба варианта в JSON
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> MUSIC_DISCS_COLLECTED =
            TRIGGERS.register("music_discs_collected", CountTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> MUSIC_DISC_OBTAINED =
            TRIGGERS.register("music_disc_obtained", CountTrigger::new);


    // --- 4. Триггеры "Количество" (поле "amount") ---
    // JSON: { "trigger": "...", "conditions": { "amount": 1000 } }
    public static final DeferredHolder<CriterionTrigger<?>, AmountTrigger> GOLD_COINS =
            TRIGGERS.register("gold_coins_earned", AmountTrigger::new);

    // --- 5. Сложные триггеры ---
    // JSON: { "trigger": "...", "conditions": { "skill": "mining", "level": 10 } }
    public static final DeferredHolder<CriterionTrigger<?>, SkillLevelTrigger> SKILL_LEVEL =
            TRIGGERS.register("skill_level_reached", SkillLevelTrigger::new);

    // --- 6. Триггеры для музыкальных коллекций ---
    // JSON: { "trigger": "...", "conditions": { "setType": "classic" } }
    public static final DeferredHolder<CriterionTrigger<?>, MusicDiscSetTrigger> MUSIC_DISC_SET =
            TRIGGERS.register("music_disc_set_collected", MusicDiscSetTrigger::new);
    
    // Триггер для получения диска из сундука
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> MUSIC_DISC_FROM_CHEST =
            TRIGGERS.register("music_disc_from_chest", CountTrigger::new);
    
    // Триггер для воспроизведения диска
    public static final DeferredHolder<CriterionTrigger<?>, CountTrigger> MUSIC_DISC_PLAYED =
            TRIGGERS.register("music_disc_played", CountTrigger::new);

    public static void register(IEventBus eventBus) {
        TRIGGERS.register(eventBus);
    }
}

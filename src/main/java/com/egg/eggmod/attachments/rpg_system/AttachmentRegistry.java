package com.egg.eggmod.attachments.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder; // Важный импорт
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class AttachmentRegistry {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Eggaddons.MODID);

    public static final Supplier<AttachmentType<PlayerProgression>> PLAYER_PROGRESSION = ATTACHMENT_TYPES.register(
            "player_progression",
            () -> AttachmentType.builder(PlayerProgression::new)
                    .serialize(new IAttachmentSerializer<CompoundTag, PlayerProgression>() {
                        @Override
                        public CompoundTag write(PlayerProgression attachment, HolderLookup.Provider provider) {
                            return attachment.serializeNBT(provider);
                        }

                        // ВОТ ПРАВИЛЬНАЯ СИГНАТУРА:
                        // 1. IAttachmentHolder (владелец данных, например Игрок)
                        // 2. Tag (сырые данные из NBT)
                        // 3. Provider (доступ к реестрам)
                        @Override
                        public PlayerProgression read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                            // Нам нужно создать новый инстанс или использовать существующий?
                            // Обычно read возвращает готовый объект.
                            // Так как у нас билдер PlayerProgression::new, мы можем создать новый и заполнить его.

                            PlayerProgression progression = new PlayerProgression();
                            progression.deserializeNBT(provider, tag);
                            return progression;
                        }
                    })
                    .build()
    );
}

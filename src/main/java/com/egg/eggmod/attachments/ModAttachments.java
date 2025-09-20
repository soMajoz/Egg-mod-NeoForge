package com.egg.eggmod.attachments;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.egg.eggmod.Eggaddons;

import java.util.function.Supplier;

public class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Eggaddons.MODID);

    public static final Supplier<AttachmentType<CooldownsData>> COOLDOWNS =
            ATTACHMENT_TYPES.register("cooldowns",
                    () -> AttachmentType.serializable(CooldownsData::new).copyOnDeath().build());

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}

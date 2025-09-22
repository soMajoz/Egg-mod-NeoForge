package com.egg.eggmod.enchantment;

import net.minecraft.resources.ResourceLocation;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class EnchantLimits {
    // null — полный запрет, число — максимальный допустимый уровень
    public static final Map<ResourceLocation, Integer> LIMITS;
    static {
        Map<ResourceLocation, Integer> m = new HashMap<>();
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "mending"), null);       // запрет[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "silk_touch"), null);    // запрет[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "sharpness"), 3);        // максимум III[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "smite"), 4);            // максимум IV[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "efficiency"), 4);       // максимум IV[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "fortune"), 2);          // максимум II[attached_file:10]
        m.put(ResourceLocation.fromNamespaceAndPath("minecraft", "unbreaking"), 2);       // максимум II[attached_file:10]
        LIMITS = Collections.unmodifiableMap(m);
    }

    private EnchantLimits() {}
}

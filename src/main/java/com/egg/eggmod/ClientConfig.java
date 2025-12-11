package com.egg.eggmod;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ClientConfig {
    public static final ClientConfig INSTANCE;
    public static final ModConfigSpec SPEC;

    public final ModConfigSpec.BooleanValue showActionBarXp;

    static {
        final Pair<ClientConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(ClientConfig::new);
        SPEC = specPair.getRight();
        INSTANCE = specPair.getLeft();
    }

    private ClientConfig(ModConfigSpec.Builder builder) {
        builder.push("gui");
        showActionBarXp = builder
                .comment("Show XP gain notification above hotbar")
                .define("showActionBarXp", true);
        builder.pop();
    }
}

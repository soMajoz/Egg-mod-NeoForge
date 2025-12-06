package com.egg.eggmod.item.custom.mjolnir;

import com.egg.eggmod.Eggaddons;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public class Broken_mace extends Item{
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "base_attack_damage"), // Уникальный ID
                                5.0,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "base_attack_speed"),
                                -3.5,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public Broken_mace(Item.Properties properties) {
        super(properties
                .rarity(Rarity.EPIC) // rarity=epic
                .fireResistant() // fire_resistant={}
                .component(DataComponents.ITEM_NAME, Component.translatable("item.eggaddons.broken_mace")
                        .withStyle(style -> style.withItalic(false))) // item_name
                .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.eggaddons.broken_mace.lore").withStyle(ChatFormatting.YELLOW).withStyle(s -> s.withItalic(false))
                )))
                // Атрибуты (Урон 5, Скорость -3.5)
                .attributes(createAttributes())
                .stacksTo(1)
        );
    }
}

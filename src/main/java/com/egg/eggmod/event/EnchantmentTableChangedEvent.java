package com.egg.eggmod.event;

import com.egg.eggmod.enchantment.EnchantmentMenuExtension;
import com.egg.eggmod.enchantment.EnchantmentMenuState;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;

import static com.egg.eggmod.enchantment.EnchantmentMenuExtension.morejs$cast;

/**
 * Server-side: fired when enchantment table context changes (item/lapis/bookshelves),
 * lets handlers mutate per-slot offers (list), clues and costs before sync.
 * Mirrors MoreJS "enchantmentTableChanged".
 */
public class EnchantmentTableChangedEvent extends Event {

    public record Context(ItemStack item,
                          ItemStack secondItem,
                          Level level,
                          BlockPos pos,
                          Player player,
                          EnchantmentMenuState state) {}

    private final Context ctx;
    private boolean itemChanged = false;
    private ItemStack item;
    private final Int2ObjectOpenHashMap<SlotData> slots = new Int2ObjectOpenHashMap<>();

    public EnchantmentTableChangedEvent(Context ctx) {
        this.ctx = Objects.requireNonNull(ctx);
        this.item = ctx.item();
    }

    public Context getContext() { return ctx; } // доступ к level/pos/player/menu/state/item/lapis[attached_file:9][attached_file:1]

    public int getSize() { return ctx.state.getMenu().costs.length; } // ровно как в JS-версии[attached_file:9]

    public ItemStack getItem() { return item; } // текущий предмет в первом слоте[attached_file:9]

    public void setItem(ItemStack item) { this.itemChanged = true; this.item = item; } // как setItem в JS[attached_file:9]

    public boolean itemWasChanged() { return itemChanged; } // как itemWasChanged в JS[attached_file:9]

    public SlotData get(int index) {
        if (index < 0 || index >= getSize()) throw new IndexOutOfBoundsException();
        return slots.computeIfAbsent(index, i -> {
            List<EnchantmentInstance> list = ctx.state().getEnchantments(i);
            return new SlotData(i, list, ctx.state().getMenu(), ctx.level());
        });
    }

    // Per-slot API, аналог EnchantmentData (урезанный к нужному)
    public static final class SlotData {
        private final int index;
        private final List<EnchantmentInstance> enchantments;
        private final EnchantmentMenu menu;
        private final Level level;

        SlotData(int index, List<EnchantmentInstance> enchantments, EnchantmentMenu menu, Level level) {
            this.index = index;
            this.enchantments = enchantments;
            this.menu = menu;
            this.level = level;
        }

        public int index() { return index; } // индекс слота[attached_file:10]

        public List<EnchantmentInstance> getEnchantments() { return enchantments; } // «живой» список как в EnchantmentData[attached_file:10]

        public void setEnchantments(List<EnchantmentInstance> list) { // заменить список оффера
            enchantments.clear();
            enchantments.addAll(list);
        }

        // Низкоуровневый доступ к clue/cost через расширение меню, как делает MoreJS
        public void setRequiredLevel(int cost) {
            var ext = morejs$cast(menu);
            ext.morejs$getCosts()[index] = cost;
        }

        public void setClue(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> ench, int clueLevel) {
            var ext = morejs$cast(menu);
            // Преобразуйте holder → int id по вашему способу, если храните int, либо адаптируйте массив под ваш формат
            // Для примера предполагаем int id доступен через Registry
            int id = this.level.registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                    .getId(ench.value());
            ext.morejs$getEnchantmentClues()[index] = id;
            ext.morejs$getLevelClues()[index] = clueLevel;
        }

        public void clearClue() {
            var ext = morejs$cast(menu);
            ext.morejs$getEnchantmentClues()[index] = -1;
            ext.morejs$getLevelClues()[index] = 0;
        }

        public Level getLevel() { return level; }

        public void removeEnchantments(BiPredicate<Holder<Enchantment>, Integer> consumer) {
            enchantments.removeIf(ei -> consumer.test(ei.enchantment, ei.level));
        }

        // Случайно выбрать «clue» из текущего списка (аналог EnchantmentData.randomClue)
        public void randomClue() {
            if (enchantments.isEmpty()) {
                clearClue();
                return;
            }
            var ext = EnchantmentMenuExtension.morejs$cast(menu);
            net.minecraft.world.item.enchantment.EnchantmentInstance ei =
                    enchantments.get(ext.morejs$getRandom().nextInt(enchantments.size()));
            // удобная перегрузка или вызов через (holder, level)
            setClue(ei.enchantment, ei.level);
        }

        public boolean removeOrClampForbidden(Map<ResourceLocation, Integer> limits) {
            if (enchantments.isEmpty()) return false;

            boolean changed = false;
            var newList = new ArrayList<EnchantmentInstance>(enchantments.size());

            for (var ei : enchantments) {
                var keyOpt = ei.enchantment.unwrapKey(); // Optional<ResourceKey<Enchantment>> [web:156]
                if (keyOpt.isEmpty()) {
                    newList.add(ei);
                    continue;
                }

                var id = keyOpt.get().location();        // ResourceLocation из ключа [web:212]
                Integer firstDisallowed = limits.get(id);
                if (firstDisallowed == null) {
                    newList.add(ei);                     // нет правила — оставляем [web:212]
                    continue;
                }

                int maxAllowed = firstDisallowed - 1;    // cap — первый запрещённый: допускаем только <= cap-1 [web:212]
                if (maxAllowed <= 0) {
                    changed = true;                      // cap<=1 → полный запрет (удаляем) [web:212]
                    continue;
                }

                if (ei.level >= firstDisallowed) {
                    newList.add(new EnchantmentInstance(ei.enchantment, maxAllowed)); // понижаем до cap-1 [web:156]
                    changed = true;
                } else {
                    newList.add(ei);
                }
            }

            if (changed) {
                setEnchantments(newList);                // заменить «живой» список офферов [web:156]
                if (newList.isEmpty()) {
                    clearClue();                         // сбросить подсказку (enchantClue/levelClue) [web:169]
                    setRequiredLevel(0);                 // обнулить стоимость для скрытия слота [web:169]
                } else {
                    randomClue();                        // переставить валидную подсказку [web:169]
                }
            }
            return changed;
        }
    }
}

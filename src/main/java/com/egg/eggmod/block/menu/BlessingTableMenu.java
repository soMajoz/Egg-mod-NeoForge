package com.egg.eggmod.block.menu;

import com.egg.eggmod.block.ModMenus;
import com.egg.eggmod.block.custom.BlessingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import javax.annotation.Nullable;

public class BlessingTableMenu extends AbstractContainerMenu {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final ResourceLocation TEMPLATE_I   = ResourceLocation.parse("eggaddons:custom_sample");
    public static final ResourceLocation TEMPLATE_II  = ResourceLocation.parse("eggaddons:custom_sample_2");
    public static final ResourceLocation TEMPLATE_III = ResourceLocation.parse("eggaddons:custom_sample_3");
    public static final ResourceLocation TEMPLATE_IV  = ResourceLocation.parse("eggaddons:custom_sample_4");

    private final ContainerLevelAccess access;
    private final Container container;
    private final Player owner;
    private BlockPos blockPos; // Сохраняем позицию для пакетов (mutable для синхронизации)
    private int templateLevel = 0;
    
    public void setBlockPos(BlockPos pos) {
        this.blockPos = pos;
    }

    public ContainerLevelAccess getAccess() {
        return access;
    }
    
    public Container getContainer() {
        return container;
    }
    
    public BlockPos getBlockPos() {
        // Если blockPos == ZERO, пытаемся получить из BlockEntity или access
        if (blockPos.equals(BlockPos.ZERO)) {
            if (container instanceof BlessingTableBlockEntity be) {
                return be.getBlockPos();
            }
            // Пытаемся получить из access (если он не NULL)
            if (access != ContainerLevelAccess.NULL) {
                return access.evaluate((level, pos) -> pos, BlockPos.ZERO);
            }
        }
        return blockPos;
    }

    public BlessingTableMenu(int id, Inventory playerInv) {
        this(id, playerInv, BlockPos.ZERO, null, playerInv.player);
    }

    public BlessingTableMenu(int id, Inventory playerInv, BlockPos pos, @Nullable Level level, Player owner) {
        super(ModMenus.BLESSING_TABLE_MENU.get(), id);
        this.owner = owner;
        this.blockPos = pos; // Сохраняем позицию

        if (level != null && level.getBlockEntity(pos) instanceof BlessingTableBlockEntity be) {
            this.container = be;
            this.access = ContainerLevelAccess.create(level, pos);
        } else {
            this.container = new SimpleContainer(7);
            this.access = ContainerLevelAccess.NULL;
        }

        // === ЦЕНТР (Слот 0) ===
        // Координаты из успешного коммита: 81, 61
        this.addSlot(new Slot(container, 0, 81, 61) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                // Только I-IV, пятый запрещен
                return id.equals(TEMPLATE_I) || id.equals(TEMPLATE_II) ||
                        id.equals(TEMPLATE_III) || id.equals(TEMPLATE_IV);
            }
            @Override public boolean mayPickup(Player player) { return true; }
            @Override
            public void setChanged() {
                super.setChanged();
                updateTemplateLevel(this.getItem());
            }
        });

        // === СЛОТЫ ВОКРУГ (1..5) ===
        // Координаты из успешного коммита
        addAroundSlot(1, 81, 19);  // Верхний
        addAroundSlot(2, 124, 40); // Правый верхний
        addAroundSlot(3, 124, 82); // Правый нижний
        addAroundSlot(4, 38, 82);  // Левый нижний
        addAroundSlot(5, 38, 40);  // Левый верхний

        // === СЛОТ УДАЧИ (Слот 6) ===
        this.addSlot(new Slot(container, 6, 147, 110) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BuiltInRegistries.ITEM.getKey(stack.getItem())
                        .equals(ResourceLocation.parse("minecraft:trial_key"));
            }
        });

        // === ИНВЕНТАРЬ ИГРОКА ===
        // Смещаем вниз, так как текстура высокая (Y=142)
        int playerInvY = 142;
        int playerInvX = 8; // Идеально центрирован для ширины 175

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9,
                        playerInvX + col * 18, playerInvY + row * 18));
            }
        }
        
        // Хотбар
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col,
                    playerInvX + col * 18, playerInvY + 58));
        }

        updateTemplateLevel(container.getItem(0));
    }

    public int getAllowedItemCount() {
        return switch (this.templateLevel) {
            case 1 -> 2;
            case 2 -> 3;
            case 3 -> 4;
            case 4 -> 5;
            default -> 0;
        };
    }

    public int getUsedSlotsCount() {
        int count = 0;
        for (int i = 1; i <= 5; i++) {
            if (!this.container.getItem(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private void addAroundSlot(int index, int x, int y) {
        this.addSlot(new Slot(container, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                // Если в слоте уже есть предмет, можно положить (заменить/стакнуть)
                if (this.hasItem()) return true;
                
                // Если слот пустой, проверяем лимит
                int limit = getAllowedItemCount();
                int used = getUsedSlotsCount();
                return used < limit;
            }

            @Override
            public boolean mayPickup(Player player) {
                return true;
            }

            @Override
            public boolean isActive() {
                // Слоты активны (видны), если есть шаблон.
                // Блокировка кладения реализована в mayPlace.
                return !container.getItem(0).isEmpty();
            }
        });
    }

    private void updateTemplateLevel(ItemStack center) {
        int oldLevel = this.templateLevel;
        this.templateLevel = 0;
        if (!center.isEmpty()) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(center.getItem());
            LOGGER.info("DEBUG: Center Item ID: {}", id); 
            
            if (id.equals(TEMPLATE_I)) templateLevel = 1;
            else if (id.equals(TEMPLATE_II)) templateLevel = 2;
            else if (id.equals(TEMPLATE_III)) templateLevel = 3;
            else if (id.equals(TEMPLATE_IV)) templateLevel = 4;
        }
        LOGGER.info("DEBUG: New Template Level: {}", templateLevel);

        // Если шаблон убрали полностью (level -> 0), возвращаем предметы
        if (this.templateLevel == 0 && oldLevel > 0 && !this.owner.level().isClientSide) {
             // Проходим по всем слотам ингредиентов (1-5)
             for (int i = 1; i <= 5; i++) {
                 ItemStack stack = this.container.getItem(i);
                 if (!stack.isEmpty()) {
                     if (!this.owner.getInventory().add(stack)) {
                         this.owner.drop(stack, false);
                     }
                     this.container.setItem(i, ItemStack.EMPTY);
                 }
             }
        }
    }
    
    public int getTemplateLevelValue() {
        return this.templateLevel;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) ->
                player.distanceToSqr(pos.getCenter()) <= 64.0, true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();
            
            int tableEnd = 7;
            int playerInvEnd = tableEnd + 27;
            int hotbarEnd = playerInvEnd + 9;

            if (index < tableEnd) {
                if (!this.moveItemStackTo(stackInSlot, tableEnd, hotbarEnd, true)) return ItemStack.EMPTY;
            } else {
                // Приоритет: Попытка положить в слот удачи (6), если это ключ
                if (BuiltInRegistries.ITEM.getKey(stackInSlot.getItem()).equals(ResourceLocation.parse("minecraft:trial_key"))) {
                    if (this.moveItemStackTo(stackInSlot, 6, 7, false)) {
                         if (stackInSlot.isEmpty()) {
                             slot.set(ItemStack.EMPTY);
                             slot.onTake(player, stackInSlot); // Важно вызвать onTake для завершения
                             return ItemStack.EMPTY;
                         }
                         // Если не все перенеслось, продолжаем попытки в другие слоты (хотя для ключа вряд ли)
                    }
                }

                if (this.getSlot(0).mayPlace(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) return ItemStack.EMPTY;
                } else {
                    // Перемещаем в слоты ингредиентов (1-5) только если есть шаблон
                    if (this.getSlot(0).hasItem()) {
                        if (!this.moveItemStackTo(stackInSlot, 1, tableEnd, false)) return ItemStack.EMPTY;
                    }
                }
            }
            if (stackInSlot.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
            if (stackInSlot.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stackInSlot);
        }
        return result;
    }
}

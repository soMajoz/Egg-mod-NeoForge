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

import javax.annotation.Nullable;

public class BlessingTableMenu extends AbstractContainerMenu {

    public static final ResourceLocation TEMPLATE_I   = ResourceLocation.parse("eggaddons:custom_sample");
    public static final ResourceLocation TEMPLATE_II  = ResourceLocation.parse("eggaddons:custom_sample_2");
    public static final ResourceLocation TEMPLATE_III = ResourceLocation.parse("eggaddons:custom_sample_3");
    public static final ResourceLocation TEMPLATE_IV  = ResourceLocation.parse("eggaddons:custom_sample_4");

    private final ContainerLevelAccess access;
    private final Container container; // либо BE, либо client-стаб
    private final Player owner;
    private int templateLevel = 0; // 0..4

    // клиентский конструктор (MenuType.MenuSupplier)
    public BlessingTableMenu(int id, Inventory playerInv) {
        this(id, playerInv, BlockPos.ZERO, null, playerInv.player);
    }

    // серверный конструктор
    public BlessingTableMenu(int id,
                             Inventory playerInv,
                             BlockPos pos,
                             @Nullable Level level,
                             Player owner) {
        super(ModMenus.BLESSING_TABLE_MENU.get(), id);
        this.owner = owner;

        if (level != null && level.getBlockEntity(pos) instanceof BlessingTableBlockEntity be) {
            this.container = be; // BE как Container
            this.access = ContainerLevelAccess.create(level, pos);
        } else {
            this.container = new SimpleContainer(6); // клиент / запасной
            this.access = ContainerLevelAccess.NULL;
        }

        // центральный слот (0)
        this.addSlot(new Slot(container, 0, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                return id.equals(TEMPLATE_I) || id.equals(TEMPLATE_II) ||
                        id.equals(TEMPLATE_III) || id.equals(TEMPLATE_IV);
            }

            @Override
            public boolean mayPickup(Player player) {
                return true;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                updateTemplateLevel(this.getItem());
            }
        });

        // вокруг 1..5
        addAroundSlot(1, 44, 35);
        addAroundSlot(2, 116, 35);
        addAroundSlot(3, 80, 17);
        addAroundSlot(4, 62, 53);
        addAroundSlot(5, 98, 53);

        // инвентарь игрока
        int startY = 84;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9,
                        8 + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col,
                    8 + col * 18, startY + 58));
        }

        updateTemplateLevel(container.getItem(0));
    }

    private void addAroundSlot(int index, int x, int y) {
        this.addSlot(new Slot(container, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true;
            }

            @Override
            public boolean mayPickup(Player player) {
                return true;
            }

            @Override
            public boolean isActive() {
                int needed = switch (templateLevel) {
                    case 1 -> 2;
                    case 2 -> 3;
                    case 3 -> 4;
                    case 4 -> 5;
                    default -> 0;
                };
                return index <= needed;
            }
        });
    }

    private void updateTemplateLevel(ItemStack center) {
        int oldLevel = this.templateLevel;
        this.templateLevel = 0;

        if (!center.isEmpty()) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(center.getItem());
            if (id.equals(TEMPLATE_I)) templateLevel = 1;
            else if (id.equals(TEMPLATE_II)) templateLevel = 2;
            else if (id.equals(TEMPLATE_III)) templateLevel = 3;
            else if (id.equals(TEMPLATE_IV)) templateLevel = 4;
        }

        // если уровня не стало (шаблон вынули) — возвращаем все предметы из слотов 1..5
        if (oldLevel > 0 && this.templateLevel == 0) {
            if (!this.owner.level().isClientSide) {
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

            int tableStart = 0;
            int tableEnd = 6; // 0..5

            int playerInvStart = tableEnd;
            int playerInvEnd = playerInvStart + 27;
            int hotbarStart = playerInvEnd;
            int hotbarEnd = hotbarStart + 9;

            if (index >= tableStart && index < tableEnd) {
                if (!this.moveItemStackTo(stackInSlot, playerInvStart, hotbarEnd, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.getSlot(0).mayPlace(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (!this.moveItemStackTo(stackInSlot, 1, tableEnd, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stackInSlot.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stackInSlot);
        }

        return result;
    }
}

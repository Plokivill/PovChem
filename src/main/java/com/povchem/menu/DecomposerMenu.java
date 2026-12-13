package com.povchem.menu;

import com.povchem.registry.PovChemMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class DecomposerMenu extends AbstractContainerMenu {
    private final Container container;
    public final ContainerData data;

    public DecomposerMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(19), new SimpleContainerData(3));
    }

    public DecomposerMenu(int syncId, Inventory playerInv, Container container, ContainerData data) {
        super(PovChemMenus.DECOMPOSER_MENU, syncId);
        this.container = container;
        this.data = data;
        checkContainerSize(container, 19);
        addDataSlots(data);

        // Входной слот (0)
        addSlot(new Slot(container, 0, 80, 16));

        // 18 выходных слотов (1..18)
        int slotIdx = 1;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(container, slotIdx++, 8 + col * 18, 62 + row * 18) {
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                });
            }
        }

        // Инвентарь игрока
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 160));
        }
    }

    @Override public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 19) {
            if (!moveItemStackTo(stack, 19, 55, true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
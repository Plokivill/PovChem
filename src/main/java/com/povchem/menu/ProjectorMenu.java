package com.povchem.menu;

import com.povchem.item.BlueprintItem;
import com.povchem.registry.PovChemMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ProjectorMenu extends AbstractContainerMenu {
    private final Container container;

    public ProjectorMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(1));
    }

    public ProjectorMenu(int syncId, Inventory playerInv, Container container) {
        super(PovChemMenus.PROJECTOR_MENU, syncId);
        this.container = container;
        checkContainerSize(container, 1);

        addSlot(new Slot(container, 0, 25, 47) {
            @Override public boolean mayPlace(ItemStack s) { return s.getItem() instanceof BlueprintItem; }
        });

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 142));
        }
    }

    @Override public boolean stillValid(Player p) { return container.stillValid(p); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof BlueprintItem) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
package com.povchem.menu;

import com.povchem.item.ElementTubeItem;
import com.povchem.registry.PovChemMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class FissionMenu extends AbstractContainerMenu {
    private final Container container;
    public final ContainerData data;

    public FissionMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(2), new SimpleContainerData(4));
    }

    public FissionMenu(int syncId, Inventory playerInv, Container container, ContainerData data) {
        super(PovChemMenus.FISSION_MENU, syncId);
        this.container = container;
        this.data = data;
        checkContainerSize(container, 2);
        addDataSlots(data);

        // Входной слот (0) и выходной слот (1)
        addSlot(new Slot(container, 0, 80, 16) {
            @Override public boolean mayPlace(ItemStack s) { return s.getItem() instanceof ElementTubeItem; }
        });
        addSlot(new Slot(container, 1, 80, 62) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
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
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, 38, true)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof ElementTubeItem) {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
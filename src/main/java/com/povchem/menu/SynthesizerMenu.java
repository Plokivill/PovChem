package com.povchem.menu;

import com.povchem.block.entity.ChemicalSynthesizerBlockEntity;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.registry.PovChemMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class SynthesizerMenu extends AbstractContainerMenu {
    private final Container container;
    public Container getContainer() { return container; }
    public final ContainerData data;

    public SynthesizerMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(28), new SimpleContainerData(3));
    }

    public SynthesizerMenu(int syncId, Inventory playerInv, Container container, ContainerData data) {
        super(PovChemMenus.SYNTHESIZER_MENU, syncId);
        this.container = container;
        this.data = data;
        checkContainerSize(container, 28);
        addDataSlots(data);

        // Слот результата (0)
        addSlot(new Slot(container, 0, 134, 18) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
            @Override public boolean mayPickup(Player p) {
                return !(container instanceof ChemicalSynthesizerBlockEntity synth) || synth.canCraftOnce();
            }
            @Override public void onTake(Player p, ItemStack taken) {
                if (container instanceof ChemicalSynthesizerBlockEntity synth) synth.tryCraftOnce();
                super.onTake(p, taken);
            }
        });

        // 3x3 матрица рецепта (1..9)
        int sIdx = 1;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                addSlot(new Slot(container, sIdx++, 62 + c * 18, 18 + r * 18) {
                    @Override public boolean mayPlace(ItemStack s) {
                        return s.getItem() instanceof ElementTubeItem || s.getItem() instanceof MoleculeTubeItem;
                    }
                });
            }
        }

        // 18 слотов хранения реагентов (10..27)
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(container, sIdx++, 8 + c * 18, 84 + r * 18) {
                    @Override public boolean mayPlace(ItemStack s) {
                        return s.getItem() instanceof ElementTubeItem || s.getItem() instanceof MoleculeTubeItem;
                    }
                });
            }
        }

        // Инвентарь игрока
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 123 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 181));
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
            if (container instanceof ChemicalSynthesizerBlockEntity synth) {
                int crafted = 0;
                while (crafted < 64 && synth.canCraftOnce()) {
                    ItemStack out = stack.copy();
                    if (!moveItemStackTo(out, 28, 64, true)) break;
                    synth.tryCraftOnce();
                    crafted += out.getCount();
                }
                return crafted > 0 ? copy : ItemStack.EMPTY;
            }
            return ItemStack.EMPTY;
        } else if (index < 28) {
            if (!moveItemStackTo(stack, 28, 64, true)) return ItemStack.EMPTY;
        } else {
            if (stack.getItem() instanceof ElementTubeItem || stack.getItem() instanceof MoleculeTubeItem) {
                if (!moveItemStackTo(stack, 10, 28, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
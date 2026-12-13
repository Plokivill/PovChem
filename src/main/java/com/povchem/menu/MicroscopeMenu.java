package com.povchem.menu;

import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.DecomposerRecipe;
import com.povchem.recipe.SynthesisRecipe;
import com.povchem.registry.PovChemItems;
import com.povchem.registry.PovChemMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MicroscopeMenu extends AbstractContainerMenu {
    private final Container container;
    private final Level level;

    public MicroscopeMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(11));
    }

    public MicroscopeMenu(int syncId, Inventory playerInv, Container container) {
        super(PovChemMenus.MICROSCOPE_MENU, syncId);
        this.container = container;
        this.level = playerInv.player.level();
        checkContainerSize(container, 11);

        // Входной слот для изучения (0)
        addSlot(new Slot(container, 0, 44, 45) {
            @Override public void setChanged() { super.setChanged(); updatePreview(); }
        });

        // Сетка предпросмотра рецепта 3x3 (1..9 - только для просмотра)
        int sIdx = 1;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                addSlot(new Slot(container, sIdx++, 98 + c * 18, 27 + r * 18) {
                    @Override public boolean mayPlace(ItemStack s) { return false; }
                    @Override public boolean mayPickup(Player p) { return false; }
                });
            }
        }

        // Слот журнала (10)
        addSlot(new Slot(container, 10, 80, 95) {
            @Override public boolean mayPlace(ItemStack s) { return s.is(PovChemItems.CHEMIST_JOURNAL); }
        });

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 135 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(playerInv, c, 8 + c * 18, 193));
        }
        updatePreview();
    }

    private void updatePreview() {
        for (int i = 1; i <= 9; i++) container.setItem(i, ItemStack.EMPTY);
        ItemStack target = container.getItem(0);
        if (target.isEmpty()) return;

        DecomposerRecipe dec = ChemRecipeRegistry.getDecomposer(target, level);
        if (dec != null && !dec.variants.isEmpty()) {
            var list = dec.variants.get(0);
            for (int i = 0; i < Math.min(9, list.size()); i++) {
                container.setItem(1 + i, list.get(i).toItemStack());
            }
            return;
        }
        SynthesisRecipe syn = ChemRecipeRegistry.getSynthesisForOutput(target);
        if (syn != null) {
            for (int i = 0; i < Math.min(9, syn.grid().size()); i++) {
                ChemStack cs = syn.grid().get(i);
                if (cs != null) container.setItem(1 + i, cs.toItemStack());
            }
        }
    }

    @Override public boolean stillValid(Player p) { return container.stillValid(p); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0 || index == 10) {
            if (!moveItemStackTo(stack, 11, 47, true)) return ItemStack.EMPTY;
        } else if (index >= 11) {
            if (stack.is(PovChemItems.CHEMIST_JOURNAL)) {
                if (!moveItemStackTo(stack, 10, 11, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
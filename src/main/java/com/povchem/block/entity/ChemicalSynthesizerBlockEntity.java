package com.povchem.block.entity;

import com.povchem.PovChemConfig;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.menu.SynthesizerMenu;
import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.SynthesisRecipe;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class ChemicalSynthesizerBlockEntity extends PoweredMachineBlockEntity implements MenuProvider {
    public static final int[] STORAGE_SLOTS = {10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27};
    public static final int[] OUTPUT_SLOTS = {0};
    private SynthesisRecipe currentRecipe;

    public final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> getEnergyStoredInt();
                case 1 -> getMaxEnergyInt();
                case 2 -> currentRecipe != null ? currentRecipe.energyCost() * PovChemConfig.synthesisMultiplier : 0;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 3; }
    };

    public ChemicalSynthesizerBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.SYNTHESIZER_BE, pos, state, 28, PovChemConfig.maxSynthesizerStorage, 1000);
    }

    public SynthesisRecipe getCurrentRecipe() { return currentRecipe; }

    public void updateRecipe() {
        List<ItemStack> grid = new ArrayList<>(9);
        for (int i = 1; i <= 9; i++) grid.add(items.get(i));
        SynthesisRecipe found = ChemRecipeRegistry.matchSynthesisGrid(grid, true);
        if (found == null) found = ChemRecipeRegistry.matchSynthesisGrid(grid, false);
        this.currentRecipe = found;
        items.set(0, found != null ? found.createOutput() : ItemStack.EMPTY);
    }

    public boolean canCraftOnce() {
        if (currentRecipe == null) return false;
        long cost = (long) currentRecipe.energyCost() * PovChemConfig.synthesisMultiplier;
        if (PovChemConfig.powerUseEnabled && energyStorage.amount < cost) return false;
        return simulateConsumeIngredients(false);
    }

    public boolean tryCraftOnce() {
        if (!canCraftOnce()) return false;
        long cost = (long) currentRecipe.energyCost() * PovChemConfig.synthesisMultiplier;
        if (!consumeEnergy(cost)) return false;
        simulateConsumeIngredients(true);
        updateRecipe();
        setChanged();
        return true;
    }

    private boolean simulateConsumeIngredients(boolean commit) {
        int[] simCounts = new int[STORAGE_SLOTS.length];
        for (int i = 0; i < STORAGE_SLOTS.length; i++) simCounts[i] = items.get(STORAGE_SLOTS[i]).getCount();

        for (ChemStack req : currentRecipe.grid()) {
            if (req == null) continue;
            int needed = req.count();
            for (int i = 0; i < STORAGE_SLOTS.length && needed > 0; i++) {
                ItemStack s = items.get(STORAGE_SLOTS[i]);
                if (s.isEmpty() || simCounts[i] <= 0) continue;
                boolean match = (req instanceof ChemStack.El el && s.getItem() instanceof ElementTubeItem && ElementTubeItem.getElement(s) == el.element())
                        || (req instanceof ChemStack.Mol mol && s.getItem() instanceof MoleculeTubeItem && MoleculeTubeItem.getMolecule(s) == mol.molecule());
                if (match) {
                    int take = Math.min(simCounts[i], needed);
                    simCounts[i] -= take;
                    needed -= take;
                }
            }
            if (needed > 0) return false;
        }

        if (commit) {
            for (int i = 0; i < STORAGE_SLOTS.length; i++) {
                ItemStack s = items.get(STORAGE_SLOTS[i]);
                if (!s.isEmpty()) s.setCount(simCounts[i]);
            }
        }
        return true;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (slot >= 1 && slot <= 9) updateRecipe();
    }

    @Override public Component getDisplayName() { return Component.translatable("block.povchem.chemical_synthesizer"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { updateRecipe(); return new SynthesizerMenu(id, inv, this, dataAccess); }
    @Override public int[] getSlotsForFace(Direction side) { return side == Direction.DOWN ? OUTPUT_SLOTS : STORAGE_SLOTS; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack s, Direction dir) { return slot >= 10 && (s.getItem() instanceof ElementTubeItem || s.getItem() instanceof MoleculeTubeItem); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack s, Direction dir) { return slot == 0 && canCraftOnce(); }
}
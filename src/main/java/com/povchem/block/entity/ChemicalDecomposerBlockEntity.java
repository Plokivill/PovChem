package com.povchem.block.entity;

import com.povchem.PovChemConfig;
import com.povchem.menu.DecomposerMenu;
import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.recipe.DecomposerRecipe;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

public class ChemicalDecomposerBlockEntity extends PoweredMachineBlockEntity implements MenuProvider {
    public static final int[] INPUT_SLOTS = {0};
    public static final int[] OUTPUT_SLOTS = {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18};
    private final List<ItemStack> buffer = new ArrayList<>();

    public final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> getEnergyStoredInt();
                case 1 -> getMaxEnergyInt();
                case 2 -> buffer.isEmpty() ? 0 : 1;
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 3; }
    };

    public ChemicalDecomposerBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.DECOMPOSER_BE, pos, state, 19, PovChemConfig.maxDecomposerStorage, 200);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChemicalDecomposerBlockEntity be) {
        if (level.isClientSide) return;
        if (!be.buffer.isEmpty()) {
            ItemStack next = be.buffer.get(0);
            if (be.insertIntoOutputs(next.copyWithCount(1))) {
                next.shrink(1);
                if (next.isEmpty()) be.buffer.remove(0);
                be.setChanged();
            }
            return;
        }
        ItemStack input = be.items.get(0);
        if (!input.isEmpty()) {
            DecomposerRecipe recipe = ChemRecipeRegistry.getDecomposer(input, level);
            if (recipe != null && be.consumeEnergy(PovChemConfig.costDecomposition)) {
                input.shrink(1);
                be.buffer.addAll(recipe.rollOutputs(level.random));
                be.setChanged();
            }
        }
    }

    private boolean insertIntoOutputs(ItemStack stack) {
        for (int slot : OUTPUT_SLOTS) {
            ItemStack cur = items.get(slot);
            if (!cur.isEmpty() && ItemStack.isSameItemSameComponents(cur, stack) && cur.getCount() + stack.getCount() <= cur.getMaxStackSize()) {
                cur.grow(stack.getCount());
                return true;
            }
        }
        for (int slot : OUTPUT_SLOTS) {
            if (items.get(slot).isEmpty()) { items.set(slot, stack); return true; }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag bufTag = new ListTag();
        for (ItemStack s : buffer) if (!s.isEmpty()) bufTag.add(s.save(registries));
        tag.put("Buffer", bufTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        buffer.clear();
        ListTag bufTag = tag.getList("Buffer", Tag.TAG_COMPOUND);
        for (int i = 0; i < bufTag.size(); i++) ItemStack.parse(registries, bufTag.getCompound(i)).ifPresent(buffer::add);
    }

    @Override public Component getDisplayName() { return Component.translatable("block.povchem.chemical_decomposer"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new DecomposerMenu(id, inv, this, dataAccess); }
    @Override public int[] getSlotsForFace(Direction side) { return side == Direction.UP ? INPUT_SLOTS : OUTPUT_SLOTS; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) { return slot == 0 && level != null && ChemRecipeRegistry.getDecomposer(stack, level) != null; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) { return slot >= 1; }
}
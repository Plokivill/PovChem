package com.povchem.block.entity;

import com.povchem.PovChemConfig;
import com.povchem.chemistry.ElementEnum;
import com.povchem.item.ElementTubeItem;
import com.povchem.menu.FissionMenu;
import com.povchem.multiblock.BlueprintData;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FissionCoreBlockEntity extends PoweredMachineBlockEntity implements MenuProvider {
    private boolean structureComplete = false;

    public final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> getEnergyStoredInt();
                case 1 -> getMaxEnergyInt();
                case 2 -> structureComplete ? 1 : 0;
                case 3 -> getEnergyNeeded();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 4; }
    };

    public FissionCoreBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.FISSION_CORE_BE, pos, state, 2, PovChemConfig.maxFissionStorage, 2000);
    }

    public boolean isStructureComplete() { return structureComplete; }

    public int getEnergyNeeded() {
        ItemStack in = items.get(0);
        if (!in.isEmpty() && in.getItem() instanceof ElementTubeItem) {
            return ElementTubeItem.getElement(in).atomicNumber * PovChemConfig.fissionMultiplier;
        }
        return 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FissionCoreBlockEntity be) {
        if (level.isClientSide) return;
        if (level.getGameTime() % 40 == 0) {
            boolean valid = BlueprintData.validateStructure(level, pos, BlueprintData.FISSION_5X5X5, 2, 2, 2);
            if (valid) BlueprintData.linkStructure(level, pos, BlueprintData.FISSION_5X5X5, 2, 2, 2, true);
            if (valid != be.structureComplete) {
                be.structureComplete = valid;
                BlueprintData.linkStructure(level, pos, BlueprintData.FISSION_5X5X5, 2, 2, 2, valid);
                be.setChanged();
            }
        }
        if (!be.structureComplete) return;

        ItemStack in = be.items.get(0);
        if (!in.isEmpty() && in.getItem() instanceof ElementTubeItem) {
            ElementEnum el = ElementTubeItem.getElement(in);
            int half = el.atomicNumber / 2;
            ElementEnum product = ElementEnum.getById(half);
            if (product != null && be.canOutput(product) && be.consumeEnergy(be.getEnergyNeeded())) {
                in.shrink(1);
                ItemStack out = be.items.get(1);
                if (out.isEmpty()) be.items.set(1, ElementTubeItem.createStack(product, 2));
                else out.grow(2);
                be.setChanged();
            }
        }
    }

    private boolean canOutput(ElementEnum product) {
        ItemStack out = items.get(1);
        if (out.isEmpty()) return true;
        return out.getItem() instanceof ElementTubeItem && ElementTubeItem.getElement(out) == product && out.getCount() + 2 <= out.getMaxStackSize();
    }

    @Override public Component getDisplayName() { return Component.translatable("block.povchem.fission_core"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new FissionMenu(id, inv, this, dataAccess); }
    @Override public int[] getSlotsForFace(Direction side) { return side == Direction.DOWN ? new int[]{1} : new int[]{0}; }
    @Override public boolean canPlaceItemThroughFace(int s, ItemStack st, Direction d) { return s == 0 && st.getItem() instanceof ElementTubeItem; }
    @Override public boolean canTakeItemThroughFace(int s, ItemStack st, Direction d) { return s == 1; }
}
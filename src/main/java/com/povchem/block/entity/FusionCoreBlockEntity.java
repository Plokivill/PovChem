package com.povchem.block.entity;

import com.povchem.PovChemConfig;
import com.povchem.chemistry.ElementEnum;
import com.povchem.item.ElementTubeItem;
import com.povchem.menu.FusionMenu;
import com.povchem.multiblock.BlueprintData;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.ChatFormatting;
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

public class FusionCoreBlockEntity extends PoweredMachineBlockEntity implements MenuProvider {
    private boolean structureComplete = false;
    private int matchedCoreY = 1;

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

    public FusionCoreBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.FUSION_CORE_BE, pos, state, 3, PovChemConfig.maxFusionStorage, 5000);
    }

    public boolean isStructureComplete() { return structureComplete; }

    public int getEnergyNeeded() {
        ElementEnum product = getFusedProduct();
        return product != null ? product.atomicNumber * PovChemConfig.fusionMultiplier : 0;
    }

    private ElementEnum getFusedProduct() {
        ItemStack left = items.get(0);
        ItemStack right = items.get(1);
        if (left.isEmpty() || right.isEmpty()) return null;
        if (!(left.getItem() instanceof ElementTubeItem) || !(right.getItem() instanceof ElementTubeItem)) return null;
        int sum = ElementTubeItem.getElement(left).atomicNumber + ElementTubeItem.getElement(right).atomicNumber;
        return ElementEnum.getById(sum);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FusionCoreBlockEntity be) {
        if (level.isClientSide) return;
        if (level.getGameTime() % 20 == 0) {
            int foundY = -1;
            if (BlueprintData.validateStructure(level, pos, BlueprintData.FUSION_13X5X13, 6, 1, 6)) foundY = 1;
            else if (BlueprintData.validateStructure(level, pos, BlueprintData.FUSION_13X5X13, 6, 2, 6)) foundY = 2;

            boolean valid = foundY != -1;
            if (valid) BlueprintData.linkStructure(level, pos, BlueprintData.FUSION_13X5X13, 6, foundY, 6, true);
            if (valid != be.structureComplete) {
                be.structureComplete = valid;
                if (valid) be.matchedCoreY = foundY;
                BlueprintData.linkStructure(level, pos, BlueprintData.FUSION_13X5X13, 6, be.matchedCoreY, 6, valid);
                be.setChanged();
            }
        }
        if (!be.structureComplete) return;

        ElementEnum product = be.getFusedProduct();
        if (product != null && be.canOutput(product) && be.consumeEnergy(be.getEnergyNeeded())) {
            be.items.get(0).shrink(1);
            be.items.get(1).shrink(1);
            ItemStack out = be.items.get(2);
            if (out.isEmpty()) be.items.set(2, ElementTubeItem.createStack(product, 1));
            else out.grow(1);
            be.setChanged();
        }
    }

    private boolean canOutput(ElementEnum product) {
        ItemStack out = items.get(2);
        if (out.isEmpty()) return true;
        return out.getItem() instanceof ElementTubeItem && ElementTubeItem.getElement(out) == product && out.getCount() + 1 <= out.getMaxStackSize();
    }

    @Override public Component getDisplayName() { return Component.translatable("block.povchem.fusion_core"); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
        if (!structureComplete && level != null && !level.isClientSide) {
            String err = BlueprintData.findFirstMismatch(level, worldPosition, BlueprintData.FUSION_13X5X13, 6, 1, 6);
            if (err != null) {
                p.sendSystemMessage(Component.literal("Missing block at: " + err).withStyle(ChatFormatting.RED));
            }
        }
        return new FusionMenu(id, inv, this, dataAccess);
    }

    @Override public int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case DOWN -> new int[]{2};
            case WEST, NORTH -> new int[]{0};
            default -> new int[]{1};
        };
    }
    @Override public boolean canPlaceItemThroughFace(int s, ItemStack st, Direction d) { return (s == 0 || s == 1) && st.getItem() instanceof ElementTubeItem; }
    @Override public boolean canTakeItemThroughFace(int s, ItemStack st, Direction d) { return s == 2; }
}
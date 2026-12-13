package com.povchem.block.entity;

import com.povchem.component.PovChemDataComponents;
import com.povchem.component.RadiationData;
import com.povchem.radiation.RadiationHandler;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LeadedChestBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);

    public LeadedChestBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.LEADED_CHEST_BE, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LeadedChestBlockEntity be) {
        if (level.isClientSide || level.getGameTime() % 20 != 0) return;
        long now = level.getGameTime();
        String dim = level.dimension().location().toString();
        for (ItemStack stack : be.items) {
            if (!stack.isEmpty() && RadiationHandler.getRadioactivity(stack).isRadioactive()) {
                stack.set(PovChemDataComponents.RADIATION_DATA, new RadiationData(now, now, dim));
            }
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) { super.saveAdditional(tag, r); ContainerHelper.saveAllItems(tag, items, r); }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) { super.loadAdditional(tag, r); ContainerHelper.loadAllItems(tag, items, r); }

    @Override public int getContainerSize() { return 9; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int s) { return items.get(s); }
    @Override public ItemStack removeItem(int s, int a) { ItemStack r = ContainerHelper.removeItem(items, s, a); if (!r.isEmpty()) setChanged(); return r; }
    @Override public ItemStack removeItemNoUpdate(int s) { return ContainerHelper.takeItem(items, s); }
    @Override public void setItem(int s, ItemStack st) { items.set(s, st); setChanged(); }
    @Override public boolean stillValid(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.distanceToSqr(worldPosition.getCenter()) <= 64.0; }
    @Override public void clearContent() { items.clear(); }

    @Override public Component getDisplayName() { return Component.translatable("block.povchem.leaded_chest"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ChestMenu(MenuType.GENERIC_9x1, id, inv, this, 1); }
}
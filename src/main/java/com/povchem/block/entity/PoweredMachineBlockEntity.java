package com.povchem.block.entity;

import com.povchem.PovChemConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import team.reborn.energy.api.base.SimpleEnergyStorage;

public abstract class PoweredMachineBlockEntity extends BlockEntity implements WorldlyContainer {
    protected final NonNullList<ItemStack> items;
    public final SimpleEnergyStorage energyStorage;

    protected PoweredMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots, long maxEnergy, long maxInsert) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slots, ItemStack.EMPTY);
        this.energyStorage = new SimpleEnergyStorage(maxEnergy, maxInsert, 0) {
            @Override
            protected void onFinalCommit() { setChanged(); }
        };
    }

    public boolean consumeEnergy(long amount) {
        if (!PovChemConfig.powerUseEnabled) return true;
        if (energyStorage.amount >= amount) {
            energyStorage.amount -= amount;
            setChanged();
            return true;
        }
        return false;
    }

    public int getEnergyStoredInt() { return (int) Math.min(Integer.MAX_VALUE, energyStorage.amount); }
    public int getMaxEnergyInt() { return (int) Math.min(Integer.MAX_VALUE, energyStorage.capacity); }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putLong("Energy", energyStorage.amount);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        energyStorage.amount = Math.min(energyStorage.capacity, tag.getLong("Energy"));
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack res = ContainerHelper.removeItem(items, slot, amount);
        if (!res.isEmpty()) setChanged();
        return res;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this && player.distanceToSqr(worldPosition.getCenter()) < 256.0;
    }
    @Override public void clearContent() { items.clear(); setChanged(); }
}
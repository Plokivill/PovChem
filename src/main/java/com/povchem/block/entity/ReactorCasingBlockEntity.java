package com.povchem.block.entity;

import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.base.SimpleEnergyStorage;

public class ReactorCasingBlockEntity extends BlockEntity implements WorldlyContainer {
    private BlockPos corePos;
    public final SimpleEnergyStorage proxyEnergy = new SimpleEnergyStorage(0, 5000, 0);

    public ReactorCasingBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.CASING_BE, pos, state);
    }

    public void setCorePos(@Nullable BlockPos pos) {
        this.corePos = pos;
        setChanged();
    }

    @Nullable
    public PoweredMachineBlockEntity getCore() {
        if (level == null || corePos == null) return null;
        BlockEntity be = level.getBlockEntity(corePos);
        return be instanceof PoweredMachineBlockEntity pm ? pm : null;
    }

    public EnergyStorage getEnergyStorage() {
        PoweredMachineBlockEntity core = getCore();
        return core != null ? core.energyStorage : proxyEnergy;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        if (corePos != null) tag.putLong("CorePos", corePos.asLong());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        corePos = tag.contains("CorePos") ? BlockPos.of(tag.getLong("CorePos")) : null;
    }

    @Override public int[] getSlotsForFace(Direction side) { var c = getCore(); return c != null ? c.getSlotsForFace(side) : new int[0]; }
    @Override public boolean canPlaceItemThroughFace(int s, ItemStack st, Direction d) { var c = getCore(); return c != null && c.canPlaceItemThroughFace(s, st, d); }
    @Override public boolean canTakeItemThroughFace(int s, ItemStack st, Direction d) { var c = getCore(); return c != null && c.canTakeItemThroughFace(s, st, d); }
    @Override public int getContainerSize() { var c = getCore(); return c != null ? c.getContainerSize() : 0; }
    @Override public boolean isEmpty() { var c = getCore(); return c == null || c.isEmpty(); }
    @Override public ItemStack getItem(int s) { var c = getCore(); return c != null ? c.getItem(s) : ItemStack.EMPTY; }
    @Override public ItemStack removeItem(int s, int a) { var c = getCore(); return c != null ? c.removeItem(s, a) : ItemStack.EMPTY; }
    @Override public ItemStack removeItemNoUpdate(int s) { var c = getCore(); return c != null ? c.removeItemNoUpdate(s) : ItemStack.EMPTY; }
    @Override public void setItem(int s, ItemStack st) { var c = getCore(); if (c != null) c.setItem(s, st); }
    @Override public boolean stillValid(Player p) { var c = getCore(); return c != null && c.stillValid(p); }
    @Override public void clearContent() { var c = getCore(); if (c != null) c.clearContent(); }
}
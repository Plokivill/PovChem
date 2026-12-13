package com.povchem.block.entity;

import com.povchem.block.GhostBlock;
import com.povchem.item.BlueprintItem;
import com.povchem.menu.ProjectorMenu;
import com.povchem.multiblock.BlueprintData;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlueprintProjectorBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public BlueprintProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(PovChemBlocks.PROJECTOR_BE, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlueprintProjectorBlockEntity be) {
        if (level.isClientSide || level.getGameTime() % 10 != 0) return;
        ItemStack bp = be.items.get(0);
        if (bp.isEmpty() || !(bp.getItem() instanceof BlueprintItem item)) return;

        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING) ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
        int[][][] pattern = item.isFusion ? BlueprintData.FUSION_13X5X13 : BlueprintData.FISSION_5X5X5;
        int coreX = item.isFusion ? 6 : 2;
        int coreY = item.isFusion ? 1 : 2;
        int coreZ = item.isFusion ? 6 : 2;
        int dist = item.isFusion ? 8 : 4;

        BlockPos corePos = pos.relative(facing, dist).above(coreY);

        for (int y = 0; y < pattern.length; y++) {
            for (int x = 0; x < pattern[y].length; x++) {
                for (int z = 0; z < pattern[y][x].length; z++) {
                    BlockPos target = corePos.offset(x - coreX, y - coreY, z - coreZ);
                    BlockState cur = level.getBlockState(target);
                    if (x == coreX && y == coreY && z == coreZ) {
                        if (cur.isAir() || cur.is(PovChemBlocks.GHOST_BLOCK)) {
                            Block coreBlock = item.isFusion ? PovChemBlocks.FUSION_CORE : PovChemBlocks.FISSION_CORE;
                            level.setBlock(target, coreBlock.defaultBlockState(), 3);
                        }
                        continue;
                    }
                    int code = pattern[y][x][z];
                    if ((code == 1 || code == 2) && cur.isAir()) {
                        level.setBlock(target, PovChemBlocks.GHOST_BLOCK.defaultBlockState().setValue(GhostBlock.TARGET_TYPE, code), 3);
                    }
                }
            }
        }
    }

    public void clearProjection() {
        if (level == null || level.isClientSide) return;
        BlockPos.betweenClosedStream(worldPosition.offset(-16, -2, -16), worldPosition.offset(16, 10, 16)).forEach(p -> {
            if (level.getBlockState(p).is(PovChemBlocks.GHOST_BLOCK)) {
                level.removeBlock(p, false);
            }
        });
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) { super.saveAdditional(tag, r); ContainerHelper.saveAllItems(tag, items, r); }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) { super.loadAdditional(tag, r); ContainerHelper.loadAllItems(tag, items, r); }
    @Override public int getContainerSize() { return 1; }
    @Override public boolean isEmpty() { return items.get(0).isEmpty(); }
    @Override public ItemStack getItem(int s) { return items.get(s); }
    @Override public ItemStack removeItem(int s, int a) {
        ItemStack r = ContainerHelper.removeItem(items, s, a);
        if (!r.isEmpty()) { clearProjection(); setChanged(); }
        return r;
    }
    @Override public ItemStack removeItemNoUpdate(int s) { clearProjection(); return ContainerHelper.takeItem(items, s); }
    @Override public void setItem(int s, ItemStack st) { items.set(s, st); if (st.isEmpty()) clearProjection(); setChanged(); }
    @Override public boolean stillValid(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.distanceToSqr(worldPosition.getCenter()) <= 64.0; }
    @Override public void clearContent() { clearProjection(); items.clear(); }
    @Override public Component getDisplayName() { return Component.translatable("block.povchem.blueprint_projector"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ProjectorMenu(id, inv, this); }
    public int autoBuildFromPlayer(Player player) {
        if (level == null || level.isClientSide) return 0;
        ItemStack bp = items.get(0);
        if (bp.isEmpty() || !(bp.getItem() instanceof BlueprintItem)) return 0;

        int placed = 0;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-16, -2, -16), worldPosition.offset(16, 10, 16))) {
            BlockState st = level.getBlockState(p);
            if (!st.is(PovChemBlocks.GHOST_BLOCK)) continue;
            int target = st.getValue(GhostBlock.TARGET_TYPE);
            Block expected = target == 2 ? PovChemBlocks.TUNGSTEN_PLATING : PovChemBlocks.FUSION_WALL;

            if (player.isCreative()) {
                level.setBlock(p, expected.defaultBlockState(), 3);
                placed++;
            } else {
                var inv = player.getInventory();
                for (int i = 0; i != inv.getContainerSize(); i++) {
                    ItemStack s = inv.getItem(i);
                    if (!s.isEmpty() && s.is(expected.asItem())) {
                        s.shrink(1);
                        level.setBlock(p, expected.defaultBlockState(), 3);
                        placed++;
                        break;
                    }
                }
            }
        }
        return placed;
    }
}
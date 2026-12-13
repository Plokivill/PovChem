package com.povchem.chemistry;

import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.registry.PovChemItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

import static com.povchem.chemistry.ElementEnum.*;
import static com.povchem.chemistry.MoleculeEnum.*;

public class ChemicalWorldReactions {
    public static void init() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.isEmpty()) return InteractionResult.PASS;

            BlockPos targetPos = hit.getBlockPos();
            BlockPos frontPos = targetPos.relative(hit.getDirection());
            BlockState targetState = world.getBlockState(targetPos);
            BlockState frontState = world.getBlockState(frontPos);

            if (stack.getItem() instanceof ElementTubeItem) {
                ElementEnum el = ElementTubeItem.getElement(stack);
                float power = getAlkaliExplosionPower(el);
                if (power > 0f && (targetState.getFluidState().is(FluidTags.WATER) || frontState.getFluidState().is(FluidTags.WATER))) {
                    if (!world.isClientSide) {
                        int count = stack.getCount();
                        consumeTube(player, stack, count);
                        float totalPower = Math.min(8.0f, power + (count - 1) * 0.15f);
                        world.explode(null, frontPos.getX() + 0.5, frontPos.getY() + 0.5, frontPos.getZ() + 0.5, totalPower, true, Level.ExplosionInteraction.BLOCK);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide);
                }
                if ((el == P || el == S) && frontState.isAir()) {
                    if (!world.isClientSide) {
                        consumeTube(player, stack, 1);
                        world.setBlock(frontPos, Blocks.FIRE.defaultBlockState(), 3);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide);
                }
            }

            if (stack.getItem() instanceof MoleculeTubeItem) {
                MoleculeEnum mol = MoleculeTubeItem.getMolecule(stack);
                if (mol == water && frontState.isAir()) {
                    if (!world.isClientSide) {
                        consumeTube(player, stack, 1);
                        world.setBlock(frontPos, Blocks.WATER.defaultBlockState(), 3);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide);
                }
                if (List.of(hcl, sulfuricAcid, phosgene).contains(mol) && (targetState.is(BlockTags.LEAVES) || targetState.is(BlockTags.PLANKS) || targetState.is(BlockTags.WOOL) || targetState.is(Blocks.GRASS_BLOCK))) {
                    if (!world.isClientSide) {
                        consumeTube(player, stack, 1);
                        world.destroyBlock(targetPos, false);
                        world.playSound(null, targetPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.4f);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide);
                }
                if (mol == siliconDioxide && frontState.isAir() && (player.isCreative() || stack.getCount() >= 4)) {
                    if (!world.isClientSide) {
                        consumeTube(player, stack, 4);
                        world.setBlock(frontPos, Blocks.SAND.defaultBlockState(), 3);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide);
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static void consumeTube(Player player, ItemStack stack, int amount) {
        if (player.isCreative()) return;
        int actual = Math.min(amount, stack.getCount());
        stack.shrink(actual);
        player.getInventory().placeItemBackInInventory(new ItemStack(PovChemItems.EMPTY_TUBE, actual));
    }

    public static void tickDroppedItemsInWater(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || level.getGameTime() % 10 != 0) return;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(32.0))) {
            if (!entity.isAlive() || !entity.isInWater()) continue;
            ItemStack st = entity.getItem();
            if (st.getItem() instanceof ElementTubeItem) {
                ElementEnum el = ElementTubeItem.getElement(st);
                float power = getAlkaliExplosionPower(el);
                if (power > 0f) {
                    int count = st.getCount();
                    entity.discard();
                    float totalPower = Math.min(8.0f, power + (count - 1) * 0.15f);
                    level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + 0.3, entity.getZ(), 20, 0.3, 0.3, 0.3, 0.05);
                    level.explode(null, entity.getX(), entity.getY(), entity.getZ(), totalPower, true, Level.ExplosionInteraction.BLOCK);
                }
            }
        }
    }

    private static float getAlkaliExplosionPower(ElementEnum el) {
        return switch (el) {
            case Li -> 0.8f;
            case Na -> 1.8f;
            case K  -> 2.8f;
            case Rb -> 4.0f;
            case Cs -> 5.5f;
            case Fr -> 7.0f;
            default -> 0f;
        };
    }
}
package com.povchem.block;

import com.mojang.serialization.MapCodec;
import com.povchem.block.entity.*;
import com.povchem.multiblock.BlueprintData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ReactorCasingBlock extends BaseEntityBlock {
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    public ReactorCasingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FORMED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ReactorCasingBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorCasingBlockEntity(pos, state);
    }

    private boolean tryOpenCore(Level level, BlockPos pos, Player player) {
        PoweredMachineBlockEntity core = null;
        if (level.getBlockEntity(pos) instanceof ReactorCasingBlockEntity casing) {
            core = casing.getCore();
        }
        if (core == null) {
            core = findAndValidateNearbyCore(level, pos, player);
            if (core != null && level.getBlockEntity(pos) instanceof ReactorCasingBlockEntity casing) {
                casing.setCorePos(core.getBlockPos());
            }
        }
        if (core instanceof MenuProvider provider) {
            player.openMenu(provider);
            return true;
        }
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        return tryOpenCore(level, pos, player) ? ItemInteractionResult.CONSUME : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return tryOpenCore(level, pos, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Nullable
    private PoweredMachineBlockEntity findAndValidateNearbyCore(Level level, BlockPos origin, Player player) {
        PoweredMachineBlockEntity unformedCore = null;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -5, -8), origin.offset(8, 5, 8))) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof FusionCoreBlockEntity fusion) {
                if (fusion.isStructureComplete()
                        || BlueprintData.validateStructure(level, p, BlueprintData.FUSION_13X5X13, 6, 1, 6)
                        || BlueprintData.validateStructure(level, p, BlueprintData.FUSION_13X5X13, 6, 2, 6)) {
                    return fusion;
                }
                unformedCore = fusion;
            }
            if (be instanceof FissionCoreBlockEntity fission) {
                if (fission.isStructureComplete()
                        || BlueprintData.validateStructure(level, p, BlueprintData.FISSION_5X5X5, 2, 2, 2)) {
                    return fission;
                }
                unformedCore = fission;
            }
        }
        if (unformedCore instanceof FusionCoreBlockEntity) {
            String err = BlueprintData.findFirstMismatch(level, unformedCore.getBlockPos(), BlueprintData.FUSION_13X5X13, 6, 1, 6);
            player.sendSystemMessage(Component.literal("[PovChem] Fusion incomplete: " + err).withStyle(ChatFormatting.YELLOW));
        } else if (unformedCore instanceof FissionCoreBlockEntity) {
            String err = BlueprintData.findFirstMismatch(level, unformedCore.getBlockPos(), BlueprintData.FISSION_5X5X5, 2, 2, 2);
            player.sendSystemMessage(Component.literal("[PovChem] Fission incomplete: " + err).withStyle(ChatFormatting.YELLOW));
        } else {
            player.sendSystemMessage(Component.literal("[PovChem] No reactor core found within 8 blocks").withStyle(ChatFormatting.GRAY));
        }
        return null;
    }
}
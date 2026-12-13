package com.povchem.block;

import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GhostBlock extends Block {
    // 1 = ожидается fusion_wall, 2 = ожидается tungsten_plating
    public static final IntegerProperty TARGET_TYPE = IntegerProperty.create("target_type", 1, 2);

    public GhostBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TARGET_TYPE, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TARGET_TYPE);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int target = state.getValue(TARGET_TYPE);
        Block expected = target == 2 ? PovChemBlocks.TUNGSTEN_PLATING : PovChemBlocks.FUSION_WALL;
        if (stack.is(expected.asItem())) {
            if (!level.isClientSide) {
                level.setBlock(pos, expected.defaultBlockState(), 3);
                if (!player.isCreative()) stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
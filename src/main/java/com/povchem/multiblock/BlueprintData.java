package com.povchem.multiblock;

import com.povchem.block.ReactorCasingBlock;
import com.povchem.block.entity.ReactorCasingBlockEntity;
import com.povchem.registry.PovChemBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlueprintData {
    public static final int[][][] FISSION_5X5X5 = new int[5][5][5];
    public static final int[][][] FUSION_13X5X13;

    static {
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                for (int z = 0; z < 5; z++) {
                    boolean border = (y == 0 || y == 4 || x == 0 || x == 4 || z == 0 || z == 4);
                    FISSION_5X5X5[y][x][z] = border ? 2 : -1;
                }
            }
        }
        FISSION_5X5X5[2][2][2] = -1;

        int w = -1, A = 1, C = 2;
        int[][] capBottom = {
            {w,w,w,w,A,A,A,A,A,w,w,w,w},
            {w,w,A,A,A,A,A,A,A,A,A,w,w},
            {w,A,A,A,C,C,C,C,C,A,A,A,w},
            {w,A,A,C,C,C,C,C,C,C,A,A,w},
            {A,A,C,C,C,C,C,C,C,C,C,A,A},
            {A,A,C,C,C,C,C,C,C,C,C,A,A},
            {A,A,C,C,C,C,C,C,C,C,C,A,A},
            {A,A,C,C,C,C,C,C,C,C,C,A,A},
            {A,A,C,C,C,C,C,C,C,C,C,A,A},
            {w,A,A,C,C,C,C,C,C,C,A,A,w},
            {w,A,A,A,C,C,C,C,C,A,A,A,w},
            {w,w,A,A,A,A,A,A,A,A,A,w,w},
            {w,w,w,w,A,A,A,A,A,w,w,w,w}
        };
        int[][] midLayer = {
            {w,w,w,w,A,A,A,A,A,w,w,w,w},
            {w,w,A,A,C,C,C,C,C,A,A,w,w},
            {w,A,C,C,w,w,w,w,w,C,C,A,w},
            {w,A,C,w,w,w,w,w,w,w,C,A,w},
            {A,C,w,w,w,w,w,w,w,w,w,C,A},
            {A,C,w,w,w,w,C,w,w,w,w,C,A},
            {A,C,w,w,w,C,w,C,w,w,w,C,A},
            {A,C,w,w,w,w,C,w,w,w,w,C,A},
            {A,C,w,w,w,w,w,w,w,w,w,C,A},
            {w,A,C,w,w,w,w,w,w,w,C,A,w},
            {w,A,C,C,w,w,w,w,w,C,C,A,w},
            {w,w,A,A,C,C,C,C,C,A,A,w,w},
            {w,w,w,w,A,A,A,A,A,w,w,w,w}
        };
        int[][] capTop = {
            {w,w,w,w,w,w,w,w,w,w,w,w,w},
            {w,w,w,w,w,w,w,w,w,w,w,w,w},
            {w,w,w,w,C,C,C,C,C,w,w,w,w},
            {w,w,w,C,C,C,C,C,C,C,w,w,w},
            {w,w,C,C,C,C,C,C,C,C,C,w,w},
            {w,w,C,C,C,C,A,C,C,C,C,w,w},
            {w,w,C,C,C,A,A,A,C,C,C,w,w},
            {w,w,C,C,C,C,A,C,C,C,C,w,w},
            {w,w,C,C,C,C,C,C,C,C,C,w,w},
            {w,w,w,C,C,C,C,C,C,C,w,w,w},
            {w,w,w,w,C,C,C,C,C,w,w,w,w},
            {w,w,w,w,w,w,w,w,w,w,w,w,w},
            {w,w,w,w,w,w,w,w,w,w,w,w,w}
        };
        FUSION_13X5X13 = new int[][][]{capBottom, midLayer, midLayer, midLayer, capTop};
    }

    public static Block getExpectedBlock(int code) {
        return switch (code) {
            case 1 -> PovChemBlocks.FUSION_WALL;
            case 2 -> PovChemBlocks.TUNGSTEN_PLATING;
            default -> null;
        };
    }

    @Nullable
    public static String findFirstMismatch(Level level, BlockPos corePos, int[][][] pattern, int coreX, int coreY, int coreZ) {
        for (int y = 0; y < pattern.length; y++) {
            for (int x = 0; x < pattern[y].length; x++) {
                for (int z = 0; z < pattern[y][x].length; z++) {
                    if (x == coreX && y == coreY && z == coreZ) continue;
                    int code = pattern[y][x][z];
                    if (code != 1 && code != 2) continue;
                    BlockPos checkPos = corePos.offset(x - coreX, y - coreY, z - coreZ);
                    BlockState state = level.getBlockState(checkPos);
                    Block expected = getExpectedBlock(code);
                    if (expected != null && !state.is(expected)) {
                        return checkPos.toShortString() + " -> " + expected.getName().getString();
                    }
                }
            }
        }
        return null;
    }

    public static boolean validateStructure(Level level, BlockPos corePos, int[][][] pattern, int coreX, int coreY, int coreZ) {
        return findFirstMismatch(level, corePos, pattern, coreX, coreY, coreZ) == null;
    }

    public static void linkStructure(Level level, BlockPos corePos, int[][][] pattern, int coreX, int coreY, int coreZ, boolean formed) {
        for (int y = 0; y < pattern.length; y++) {
            for (int x = 0; x < pattern[y].length; x++) {
                for (int z = 0; z < pattern[y][x].length; z++) {
                    if (x == coreX && y == coreY && z == coreZ) continue;
                    int code = pattern[y][x][z];
                    if (code != 1 && code != 2) continue;
                    BlockPos p = corePos.offset(x - coreX, y - coreY, z - coreZ);
                    BlockState st = level.getBlockState(p);
                    if (st.hasProperty(ReactorCasingBlock.FORMED) && st.getValue(ReactorCasingBlock.FORMED) != formed) {
                        level.setBlock(p, st.setValue(ReactorCasingBlock.FORMED, formed), 3);
                    }
                    if (level.getBlockEntity(p) instanceof ReactorCasingBlockEntity casing) {
                        casing.setCorePos(formed ? corePos : null);
                    }
                }
            }
        }
    }
}
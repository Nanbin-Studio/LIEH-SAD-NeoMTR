package com.Nanbin.Registry.RegBlock;

import mtr.block.BlockAPGDoor;
import mtr.block.BlockAPGGlassEnd;
import mtr.block.BlockPSDAPGGlassBase;
import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** CRT APG rows are numbered by ascending world coordinate, not by player yaw. */
public class BlockNumberedDoor extends BlockAPGDoor {
    private static final BooleanProperty REVERSE = BooleanProperty.create("sort_from_right");
    private static final int LIMIT = 512;

    public BlockNumberedDoor(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(REVERSE, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(REVERSE);
    }

    @Override public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) return super.useWithoutItem(state, world, pos, player, hit);
        return IBlock.checkHoldingBrush(world, player, () -> {
            boolean reverse = !state.getValue(REVERSE);
            Direction facing = state.getValue(FACING);
            Direction axis = facing.getClockWise();
            BlockPos start = state.getValue(SIDE) == EnumSide.RIGHT ? pos.relative(axis.getOpposite()) : pos;
            for (int step : new int[]{-1, 1}) {
                for (int i = step < 0 ? 0 : 1; i <= LIMIT; i++) {
                    BlockPos upper = start.relative(axis, step * i);
                    if (!world.hasChunkAt(upper)) break;
                    BlockState other = world.getBlockState(upper);
                    if (!wall(other, facing)) break;
                    if (other.getBlock() instanceof BlockNumberedDoor) {
                        world.setBlock(upper, other.setValue(REVERSE, reverse), Block.UPDATE_CLIENTS);
                        BlockState lower = world.getBlockState(upper.below());
                        if (lower.is(other.getBlock())) world.setBlock(upper.below(), lower.setValue(REVERSE, reverse), Block.UPDATE_CLIENTS);
                    }
                }
            }
            player.sendOverlayMessage(Component.translatable("tooltip.nanbin.apg_door_sort_from_" + (reverse ? "right" : "left")));
        });
    }

    private static boolean wall(BlockState state, Direction facing) {
        Block block = state.getBlock();
        return (block instanceof BlockNumberedDoor || block instanceof Glass || block instanceof End) && state.getValue(FACING) == facing;
    }

    public static int number(Level world, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction axis = facing.getAxis() == Direction.Axis.X ? Direction.NORTH : Direction.WEST;
        if (state.getValue(REVERSE)) axis = axis.getOpposite();
        int number = 1;
        for (int i = 1; i <= LIMIT; i++) {
            BlockPos p = pos.relative(axis, i);
            if (!world.hasChunkAt(p)) break;
            BlockState other = world.getBlockState(p);
            if (!wall(other, facing)) break;
            if (other.getBlock() instanceof BlockNumberedDoor && other.getValue(SIDE) == EnumSide.LEFT) number++;
        }
        return number;
    }

    public static class End extends BlockAPGGlassEnd {
        public End(Properties properties) { super(properties); }
    }

    public static class Glass extends BlockPSDAPGGlassBase {
        private static final IntegerProperty COUNT = IntegerProperty.create("side_count", 1, 3);
        private static final EnumProperty<EnumSide> MODE = EnumProperty.create("mode", EnumSide.class);

        public Glass(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(COUNT, 1).setValue(MODE, EnumSide.SINGLE));
        }

        @Override protected boolean isAPG() { return true; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(COUNT, MODE);
        }

        @Override public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
            if (hit.getLocation().y - Math.floor(hit.getLocation().y) <= .21875) return super.useWithoutItem(state, world, pos, player, hit);
            return IBlock.checkHoldingBrush(world, player, () -> {
                Direction facing = state.getValue(FACING);
                Direction right = facing.getClockWise();
                BlockPos base = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
                int leftCount = adjacent(world, base, right.getOpposite(), facing);
                int rightCount = adjacent(world, base, right, facing);
                if (leftCount + rightCount > 2) {
                    leftCount = leftCount >= rightCount ? 1 : 0;
                    rightCount = 1 - leftCount;
                }
                int count = leftCount + rightCount + 1;
                for (int i = -leftCount; i <= rightCount; i++) {
                    EnumSide mode = count == 1 ? EnumSide.SINGLE : i == -leftCount ? EnumSide.LEFT : i == rightCount ? EnumSide.RIGHT : EnumSide.MIDDLE;
                    for (int y = 0; y < 2; y++) {
                        BlockPos target = base.relative(right, i).above(y);
                        BlockState part = world.getBlockState(target);
                        if (part.is(this)) world.setBlockAndUpdate(target, part.setValue(COUNT, count).setValue(MODE, mode).setValue(SIDE_EXTENDED, mode));
                    }
                }
            });
        }

        private int adjacent(Level world, BlockPos pos, Direction axis, Direction facing) {
            for (int i = 1; i <= 3; i++) {
                BlockState part = world.getBlockState(pos.relative(axis, i));
                if (!part.is(this) || part.getValue(FACING) != facing) return i - 1;
            }
            return 3;
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return IBlock.getVoxelShapeByDirection(0, 0, 0, 16, state.getValue(HALF) == DoubleBlockHalf.UPPER ? 2 : 16, 4, state.getValue(FACING));
        }

        @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return IBlock.getVoxelShapeByDirection(0, 0, 0, 16, state.getValue(HALF) == DoubleBlockHalf.UPPER ? 8 : 16, 4, state.getValue(FACING));
        }
    }
}

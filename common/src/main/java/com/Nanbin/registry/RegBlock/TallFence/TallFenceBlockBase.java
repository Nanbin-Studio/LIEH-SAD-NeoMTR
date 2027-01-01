package com.Nanbin.Registry.RegBlock.TallFence;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lower three blocks of the Nanbin tall fences.
 *
 * <p>Upstream ({@code 1.20.1+mtr3}) {@code com.Nanbin.Registry.RegBlock.TallFence.BlockBlueFence},
 * {@code BlockGreenFence} and {@code BlockMetalFence} shared the same behaviour and shapes; the
 * shared logic lives here so the three coloured blocks stay identical. Placing one item places
 * three lower blocks and the matching {@link TallFenceTopBlockBase} at the fourth position.
 * Breaking any block of the column clears the rest of the column; the vanilla loot table of the
 * block that was actually broken provides the drop.</p>
 */
public abstract class TallFenceBlockBase extends Block {

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE_SOUTH = Shapes.or(
            Block.box(15, 0, 0, 16, 16, 2),
            Block.box(0, 0, 0, 1, 16, 2),
            Block.box(1, 0, 0, 15, 16, 1)
    );
    private static final VoxelShape SHAPE_WEST = Block.box(14, 0, 0, 16, 16, 16);
    private static final VoxelShape SHAPE_NORTH = Shapes.or(
            Block.box(15, 0, 14, 16, 16, 16),
            Block.box(0, 0, 14, 1, 16, 16),
            Block.box(1, 0, 15, 15, 16, 16)
    );
    private static final VoxelShape SHAPE_EAST = Block.box(0, 0, 0, 2, 16, 16);

    private final TallFenceFamily family;

    protected TallFenceBlockBase(Properties properties, TallFenceFamily family) {
        super(properties);
        this.family = family;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public TallFenceFamily family() {
        return family;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        final Level level = context.getLevel();
        if (level.isClientSide()) {
            return null;
        }

        final BlockPos clickPos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection().getOpposite();
        if (facing.getAxis().isVertical()) {
            facing = Direction.NORTH;
        }

        for (int i = 0; i < 4; i++) {
            if (!level.getBlockState(clickPos.above(i)).canBeReplaced(context)) {
                return null;
            }
        }

        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }
        final Direction facing = state.getValue(FACING);
        final BlockState lowerState = this.defaultBlockState().setValue(FACING, facing);
        level.setBlock(pos.above(1), lowerState, Block.UPDATE_ALL);
        level.setBlock(pos.above(2), lowerState, Block.UPDATE_ALL);
        level.setBlock(pos.above(3), com.Nanbin.Blocks.Blocks.topOf(family).defaultBlockState().setValue(FACING, facing), Block.UPDATE_ALL);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            destroyColumn(level, pos, family);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public static boolean isPart(Block block, TallFenceFamily family) {
        if (block instanceof TallFenceBlockBase lower) {
            return lower.family == family;
        }
        if (block instanceof TallFenceTopBlockBase top) {
            return top.family() == family;
        }
        return false;
    }

    /**
     * Removes every connected block of this fence family except {@code keptPos}. The outer
     * {@code destroyBlock} flow removes {@code keptPos} itself right after {@code playerWillDestroy}
     * and then runs its loot table, so leaving it in place keeps vanilla drops working exactly once.
     */
    public static void destroyColumn(Level level, BlockPos changedPos, TallFenceFamily family) {
        BlockPos bottomPos = changedPos;
        while (isPart(level.getBlockState(bottomPos.below()).getBlock(), family)) {
            bottomPos = bottomPos.below();
        }

        BlockPos topPos = changedPos;
        while (isPart(level.getBlockState(topPos.above()).getBlock(), family)) {
            topPos = topPos.above();
        }

        BlockPos current = bottomPos;
        while (true) {
            if (!current.equals(changedPos) && isPart(level.getBlockState(current).getBlock(), family)) {
                level.setBlock(current, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            if (current.equals(topPos)) {
                break;
            }
            current = current.above();
        }
    }
}

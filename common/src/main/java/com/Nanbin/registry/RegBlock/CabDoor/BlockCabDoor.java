package com.Nanbin.Registry.RegBlock.CabDoor;

import mtr.Items;
import mtr.block.BlockDirectionalDoubleBlockBase;
import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockCabDoor extends DoorBlock {
    private final boolean low;

    public BlockCabDoor(Properties properties, boolean low) {
        super(BlockSetType.IRON, properties);
        this.low = low;
    }

    @Override public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (world.isClientSide()) return InteractionResult.SUCCESS;
        if (!player.isHolding(Items.DRIVER_KEY.get())) {
            player.sendOverlayMessage(Component.translatable("tips.cabdoor.has.nokey"));
            return InteractionResult.FAIL;
        }
        boolean opening = !state.getValue(OPEN);
        world.setBlock(pos, state.setValue(OPEN, opening), 10);
        player.sendOverlayMessage(Component.translatable(opening ? "tips.cabdoor.open" : "tips.cabdoor.close"));
        return InteractionResult.SUCCESS;
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        VoxelShape shape = super.getShape(state, world, pos, context);
        return low && state.getValue(HALF) == DoubleBlockHalf.UPPER
                ? Shapes.join(shape, Block.box(0, 0, 0, 16, 10, 16), net.minecraft.world.phys.shapes.BooleanOp.AND) : shape;
    }

    public static final class Fence extends BlockDirectionalDoubleBlockBase {
        private static final IntegerProperty NUMBER = IntegerProperty.create("number", 1, 7);
        private final boolean corner;

        public Fence(Properties properties, boolean corner) {
            super(properties);
            this.corner = corner;
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, NUMBER);
        }

        @Override public BlockState getAdditionalState(BlockPos pos, Direction facing) {
            int n = Math.floorMod(pos.getX() + pos.getZ(), 7);
            return defaultBlockState().setValue(NUMBER, facing == Direction.NORTH || facing == Direction.EAST ? n + 1 : 7 - n);
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            Direction facing = state.getValue(FACING);
            VoxelShape main = IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 16, 3, facing);
            return corner ? Shapes.or(main, IBlock.getVoxelShapeByDirection(0, 0, 2, 3, 16, 16, facing)) : main;
        }

        @Override public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }
    }
}

package com.Nanbin.Registry.RegBlock;

import com.mojang.serialization.Codec;
import mtr.block.BlockRailwaySign;
import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import mtr.mappings.BlockEntityMapper;
import mtr.packet.PacketTrainDataGuiServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.Nanbin.Registry.RegBlock.SignContent;

public class BlockCRTRailwaySign extends BlockRailwaySign {
    private final String suffix;

    public BlockCRTRailwaySign(Properties properties, String suffix, int length, boolean odd) {
        super(properties, length, odd);
        this.suffix = suffix;
    }

    @Override
    public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
        return length == 0 ? null : new Entity(pos, state);
    }

    public static final class Entity extends TileEntityRailwaySign {
        private final boolean wall;
        private String layout = "", routeNumbers = "", cellColors = "";
        private long[] routeColors = new long[0];

        public String layout() { return layout; }

        public void saveLayout(String value) {
            layout = value;
            setChanged();
            syncData();
        }

        public Entity(BlockPos pos, BlockState state) {
            this((BlockCRTRailwaySign) state.getBlock(), pos, state);
        }

        private Entity(BlockCRTRailwaySign sign, BlockPos pos, BlockState state) {
            super(SignContent.TYPES.get(sign.suffix).get(), sign.length, pos, state);
            wall = sign instanceof Wall;
        }

        // Keep the original editor's extra fields intact even when editing the MTR cell grid.
        @Override
        public void readCompoundTag(ValueInput input) {
            super.readCompoundTag(input);
            String prefix = wall ? "wall_" : "crt_";
            layout = input.getStringOr("crt_sign_layout", "");
            cellColors = input.getStringOr("crt_cell_colors", "");
            routeNumbers = input.getStringOr(prefix + "route_numbers", "");
            routeColors = input.read(prefix + "route_colors", Codec.LONG_STREAM).map(java.util.stream.LongStream::toArray).orElseGet(() -> new long[0]);
            if (wall) {
                String[] ids = getSignIds();
                for (int i = 0; i < ids.length; i++) {
                    if (ids[i] != null) continue;
                    String id = input.getStringOr("wall_sign_id_" + i, i == 0 ? input.getStringOr("wall_sign_id", "") : "");
                    ids[i] = id.isEmpty() ? null : id;
                }
                input.read("selected_ids", Codec.LONG_STREAM).ifPresent(stream -> stream.forEach(getSelectedIds()::add));
            }
        }

        @Override
        public void writeCompoundTag(ValueOutput output) {
            super.writeCompoundTag(output);
            String prefix = wall ? "wall_" : "crt_";
            output.putString("crt_sign_layout", layout);
            output.putString("crt_cell_colors", cellColors);
            output.putString(prefix + "route_numbers", routeNumbers);
            output.store(prefix + "route_colors", Codec.LONG_STREAM, java.util.Arrays.stream(routeColors));
            if (wall) {
                String[] ids = getSignIds();
                output.putString("wall_sign_id", ids[0] == null ? "" : ids[0]);
                for (int i = 0; i < ids.length; i++) output.putString("wall_sign_id_" + i, ids[i] == null ? "" : ids[i]);
            }
        }
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (world.isClientSide() || length == 0 || this instanceof Wall) return;
        Direction facing = state.getValue(FACING);
        Direction along = facing.getClockWise();
        int count = (length - (4 - getXStart() / 4)) / 2;
        for (int i = 1; i <= count; i++) {
            String part = "common";
            if (isOdd && i == (count + 1) / 2) part = "odd";
            if (!isOdd && i == count / 2) part = "even_1";
            if (!isOdd && i == count / 2 + 1) part = "even_2";
            Block middle = SignContent.BLOCKS.get("middle_" + part).get();
            world.setBlock(pos.relative(along, i), middle.defaultBlockState().setValue(FACING, facing), 3);
        }
        world.setBlock(pos.relative(along, count + 1), state.setValue(FACING, facing.getOpposite()), 3);
        state.updateNeighbourShapes(world, pos, 3);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction side, BlockPos other, BlockState adjacent, RandomSource random) {
        Direction along = state.getValue(FACING).getClockWise();
        if (side == along || (length == 0 && side == along.getOpposite())) {
            if (!(adjacent.getBlock() instanceof BlockCRTRailwaySign) || adjacent.getBlock() instanceof Wall) return Blocks.AIR.defaultBlockState();
        }
        return state;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return IBlock.checkHoldingBrush(world, player, () -> {
            if (!(player instanceof ServerPlayer serverPlayer)) return;
            Direction facing = state.getValue(FACING);
            if (this instanceof Wall) {
                PacketTrainDataGuiServer.openRailwaySignScreenS2C(serverPlayer, pos);
                return;
            }
            if (hit.getDirection().getAxis() != facing.getAxis()) return;
            Direction target = hit.getDirection().getOpposite();
            // A length-11 span has at most five intermediate blocks. Never scan into another span.
            for (int i = 0; i <= 6; i++) {
                BlockPos check = pos.relative(target.getCounterClockWise(), i);
                BlockState part = world.getBlockState(check);
                if (!(part.getBlock() instanceof BlockCRTRailwaySign sign) || sign instanceof Wall) return;
                if (sign.length > 0 && part.getValue(FACING) == target) {
                    PacketTrainDataGuiServer.openRailwaySignScreenS2C(serverPlayer, check);
                    return;
                }
            }
        });
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return IBlock.getVoxelShapeByDirection(length == 0 ? 0 : getXStart() - 0.5, -1, 7, 16, 10, 9, state.getValue(FACING));
    }

    public static final class Wall extends BlockCRTRailwaySign {
        private static final BooleanProperty LEFT = BooleanProperty.create("left");
        private static final BooleanProperty RIGHT = BooleanProperty.create("right");

        public Wall(Properties properties, String suffix) {
            super(properties, suffix, 2, false);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, LEFT, RIGHT);
        }

        private BlockState connect(BlockState state, BlockGetter world, BlockPos pos, BooleanProperty key, Direction side) {
            BlockState other = world.getBlockState(pos.relative(side));
            return state.setValue(key, other.is(this) && other.getValue(FACING) == state.getValue(FACING));
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            Direction face = context.getClickedFace();
            Direction facing = face.getAxis().isVertical() ? context.getHorizontalDirection() : face.getOpposite();
            BlockState state = defaultBlockState().setValue(FACING, facing);
            state = connect(state, context.getLevel(), context.getClickedPos(), LEFT, facing.getCounterClockWise());
            return connect(state, context.getLevel(), context.getClickedPos(), RIGHT, facing.getClockWise());
        }

        @Override
        protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos,
                                         Direction side, BlockPos other, BlockState adjacent, RandomSource random) {
            Direction facing = state.getValue(FACING);
            if (side == facing.getCounterClockWise()) return connect(state, world, pos, LEFT, side);
            if (side == facing.getClockWise()) return connect(state, world, pos, RIGHT, side);
            return state;
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return IBlock.getVoxelShapeByDirection(0, 3, 0, 16, 13, 2, state.getValue(FACING));
        }
    }

    public static final class Pole extends BlockDirectionalMapper {
        public Pole(Properties properties) { super(properties); }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return IBlock.getVoxelShapeByDirection(7.5, 0, 0, 8.5, 16, 1, state.getValue(FACING));
        }
    }
}

package com.Nanbin.name;

import com.Nanbin.registry.NanbinCreativeTabs;
import com.Nanbin.registry.NanbinRegistry;
import mtr.BrandNewEpicRegistryObject;
import mtr.RegistryObject;
import mtr.block.BlockStationNameBase;
import mtr.block.IBlock;
import mtr.mappings.BlockEntityClientSerializableMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class NameContent {
    private NameContent() {}

    enum Kind {
        CRT1("crt_station_name_1"), CRT2("crt_station_name_2"), ORDINARY("ordinary_station_name"),
        ROAD("road_name_block"), INFO("crt_station_info_1"), DOUBLE("crt_station_info_1_double");

        final String id;
        final BrandNewEpicRegistryObject<Block> block;
        final RegistryObject<BlockEntityType<PanelEntity>> entity;

        Kind(String id) {
            this.id = id;
            block = new BrandNewEpicRegistryObject<>(key -> {
                var properties = BlockBehaviour.Properties.of().setId(key).strength(1).noOcclusion();
                if (info()) return new InfoPanel(properties, this);
                if (wide()) return new WidePanel(properties, this);
                return new Panel(properties, this);
            });
            entity = new RegistryObject<>(() -> mtr.Registry.getBlockEntityType(PanelEntity::new, block.get()));
        }

        boolean info() { return this == INFO || this == DOUBLE; }
        boolean wide() { return info() || this == ROAD; }
    }

    public static void register() {
        for (Kind kind : Kind.values()) {
            NanbinRegistry.registerBlock(kind.id, kind.block);
            NanbinRegistry.registerBlockItem(kind.id, kind.block, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
            NanbinRegistry.registerBlockEntityType(kind.id, kind.entity);
        }
    }

    static class Panel extends BlockStationNameBase {
        final Kind kind;
        Panel(Properties properties, Kind kind) { super(properties); this.kind = kind; }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return IBlock.getVoxelShapeByDirection(1, 0, 0, 15, 16, 1, state.getValue(FACING));
        }

        BlockPos center(BlockState state, BlockPos pos) { return pos; }

        @Override public PanelEntity createBlockEntity(BlockPos pos, BlockState state) {
            return center(state, pos).equals(pos) ? new PanelEntity(pos, state) : null;
        }

        @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!player.mayBuild()) return InteractionResult.PASS;
            return IBlock.checkHoldingBrush(level, player, () -> {
                if (level.getBlockEntity(center(state, pos)) instanceof PanelEntity entity && entity.kind == kind) {
                    Component label = player.getOffhandItem().get(DataComponents.CUSTOM_NAME);
                    if (player.isShiftKeyDown()) entity.label = "";
                    else if (label != null) entity.label = label.getString();
                    else entity.alternate = !entity.alternate;
                    entity.setChanged();
                    entity.syncData();
                }
            });
        }
    }

    private static class WidePanel extends Panel {
        static final EnumProperty<IBlock.EnumSide> SIDE = EnumProperty.create("side", IBlock.EnumSide.class, side -> side != IBlock.EnumSide.SINGLE);
        static final IntegerProperty ROW = IntegerProperty.create("row", 0, 2);
        static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
        static final IBlock.EnumSide[] SIDES = {IBlock.EnumSide.LEFT, IBlock.EnumSide.MIDDLE, IBlock.EnumSide.RIGHT};
        WidePanel(Properties properties, Kind kind) { super(properties, kind); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(SIDE);
        }

        @Override BlockPos center(BlockState state, BlockPos pos) {
            int offset = switch (state.getValue(SIDE)) { case LEFT -> 1; case RIGHT -> -1; default -> 0; };
            return pos.relative(state.getValue(FACING).getClockWise(), offset).above(kind.info() ? 1 - state.getValue(ROW) : 0);
        }

        private BlockState part(Direction facing, int x, int y) {
            BlockState state = defaultBlockState().setValue(FACING, facing).setValue(SIDE, SIDES[x]);
            return kind.info() ? state.setValue(ROW, y).setValue(HALF, y == 2 ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER) : state;
        }

        private BlockPos origin(BlockPos center, Direction facing) {
            return center.relative(facing.getCounterClockWise()).below(kind.info() ? 1 : 0);
        }

        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            Direction facing = context.getHorizontalDirection();
            Level level = context.getLevel();
            BlockPos start = kind.info() ? context.getClickedPos() : origin(context.getClickedPos(), facing);
            for (int y = 0; y < (kind.info() ? 3 : 1); y++) for (int x = 0; x < 3; x++) {
                BlockPos p = start.relative(facing.getClockWise(), x).above(y);
                if (level.isOutsideBuildHeight(p) || !level.getWorldBorder().isWithinBounds(p) || !level.getBlockState(p).canBeReplaced(context)) return null;
            }
            return part(facing, kind.info() ? 0 : 1, 0);
        }

        private void updateParts(Level level, BlockPos pos, BlockState state, boolean placing) {
            if (level.isClientSide()) return;
            Direction facing = state.getValue(FACING);
            BlockPos start = origin(center(state, pos), facing);
            for (int y = 0; y < (kind.info() ? 3 : 1); y++) for (int x = 0; x < 3; x++) {
                BlockPos p = start.relative(facing.getClockWise(), x).above(y);
                if (p.equals(pos)) continue;
                BlockState target = part(facing, x, y);
                if (placing) level.setBlockAndUpdate(p, target);
                else if (level.getBlockState(p) == target) level.destroyBlock(p, false);
            }
        }

        @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            updateParts(level, pos, state, true);
        }

        @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            updateParts(level, pos, state, false);
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            int inset = kind.info() ? 1 : 8;
            return IBlock.getVoxelShapeByDirection(state.getValue(SIDE) == IBlock.EnumSide.LEFT ? inset : 0, 0, kind.info() ? 6 : 7,
                    state.getValue(SIDE) == IBlock.EnumSide.RIGHT ? 16 - inset : 16, 16, kind.info() ? 10 : 9, state.getValue(FACING));
        }
    }

    private static final class InfoPanel extends WidePanel {
        InfoPanel(Properties properties, Kind kind) { super(properties, kind); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(ROW, HALF);
        }
    }

    static final class PanelEntity extends BlockEntityClientSerializableMapper {
        final Kind kind;
        String label = "";
        boolean alternate;
        PanelEntity(BlockPos pos, BlockState state) {
            super(((Panel) state.getBlock()).kind.entity.get(), pos, state);
            kind = ((Panel) state.getBlock()).kind;
        }

        @Override public void readCompoundTag(ValueInput in) {
            label = in.getStringOr("roadNameText1", "");
            alternate = in.getBooleanOr("crt_flip", false);
        }
        @Override public void writeCompoundTag(ValueOutput out) {
            out.putString("roadNameText1", label);
            out.putBoolean("crt_flip", alternate);
        }
    }
}

package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import mtr.block.BlockAPGDoor;
import mtr.block.BlockAPGGlass;
import mtr.block.BlockAPGGlassEnd;
import mtr.block.BlockPSDAPGDoorBase;
import mtr.block.BlockPSDDoor;
import mtr.block.BlockPSDGlass;
import mtr.block.BlockPSDGlassEnd;
import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Set;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.BlockCRTPlatform} (1.20.1+mtr3).
 *
 * <p>The platform block keeps the MTR door detection logic: it looks at the block above and,
 * when it is a PSD / APG door or glass piece, copies that block's FACING and stores the door
 * family in {@code door_type}; {@code side} (0..4) encodes whether the platform sits to the
 * left / right / middle of a door row, mirroring {@code mtr.block.BlockPlatform}.</p>
 *
 * <p>Upstream additionally tested the Nanbin CRT APG doorway blocks
 * ({@code crt_apg_door_1/2}, {@code crt_apg_glass_1/2}, {@code crt_apg_glass_end_1/2}) with
 * {@code instanceof}. Those classes are not part of this migration slice, so the same six
 * registry ids are recognised by name instead; once those blocks are registered under their
 * upstream ids the platform reacts to them exactly like upstream.</p>
 */
public class BlockCRTPlatform extends BlockDirectionalMapper {

    private static final Set<String> CRT_APG_BLOCK_PATHS = Set.of(
            "crt_apg_door_1", "crt_apg_door_2",
            "crt_apg_glass_1", "crt_apg_glass_2",
            "crt_apg_glass_end_1", "crt_apg_glass_end_2"
    );

    private final boolean isIndented;

    public static final EnumProperty<EnumDoorType> DOOR_TYPE = EnumProperty.create("door_type", EnumDoorType.class);
    public static final IntegerProperty SIDE = IntegerProperty.create("side", 0, 4);

    public BlockCRTPlatform(Properties properties, boolean isIndented) {
        super(properties);
        this.isIndented = isIndented;
        registerDefaultState(defaultBlockState().setValue(DOOR_TYPE, EnumDoorType.NONE));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos posFrom, BlockState newState, RandomSource random) {
        return getActualState(world, pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        if (isIndented) {
            final Direction facing = IBlock.getStatePropertySafe(state, FACING);
            return Shapes.or(IBlock.getVoxelShapeByDirection(0, 0, 6, 16, 13, 16, facing), Block.box(0, 12, 0, 16, 16, 16));
        } else {
            return super.getShape(state, world, pos, context);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DOOR_TYPE, SIDE);
    }

    private BlockState getActualState(BlockGetter world, BlockPos pos, BlockState state) {
        Direction facing = IBlock.getStatePropertySafe(state, FACING);

        final BlockState stateAbove = world.getBlockState(pos.above());
        final Block blockAbove = stateAbove.getBlock();

        final EnumDoorType doorType;
        if (blockAbove instanceof BlockPSDDoor || blockAbove instanceof BlockPSDGlass || blockAbove instanceof BlockPSDGlassEnd) {
            doorType = EnumDoorType.PSD;
            facing = IBlock.getStatePropertySafe(stateAbove, FACING);
        } else if (blockAbove instanceof BlockAPGDoor || blockAbove instanceof BlockAPGGlass || blockAbove instanceof BlockAPGGlassEnd || isCrtApgBlock(blockAbove)) {
            doorType = EnumDoorType.APG;
            facing = IBlock.getStatePropertySafe(stateAbove, FACING);
        } else {
            doorType = EnumDoorType.NONE;
        }

        final boolean aboveIsDoor = blockAbove instanceof BlockPSDAPGDoorBase;
        final BlockState stateLeftAbove = world.getBlockState(pos.above().relative(facing.getCounterClockWise()));
        final boolean leftAboveIsDoor = stateLeftAbove.getBlock() instanceof BlockPSDAPGDoorBase;
        final BlockState stateRightAbove = world.getBlockState(pos.above().relative(facing.getClockWise()));
        final boolean rightAboveIsDoor = stateRightAbove.getBlock() instanceof BlockPSDAPGDoorBase;

        int side;
        if (aboveIsDoor && rightAboveIsDoor) {
            side = 2;
        } else if (aboveIsDoor && leftAboveIsDoor) {
            side = 3;
        } else if (rightAboveIsDoor) {
            side = 1;
            facing = IBlock.getStatePropertySafe(stateRightAbove, FACING);
        } else if (leftAboveIsDoor) {
            side = 4;
            facing = IBlock.getStatePropertySafe(stateLeftAbove, FACING);
        } else {
            side = 0;
        }

        return state.setValue(FACING, facing).setValue(DOOR_TYPE, doorType).setValue(SIDE, side);
    }

    private static boolean isCrtApgBlock(Block block) {
        final Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return id != null && Init.MOD_ID.equals(id.getNamespace()) && CRT_APG_BLOCK_PATHS.contains(id.getPath());
    }

    public enum EnumDoorType implements StringRepresentable {

        NONE("none"), PSD("psd"), APG("apg");

        private final String name;

        EnumDoorType(String nameIn) {
            name = nameIn;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}

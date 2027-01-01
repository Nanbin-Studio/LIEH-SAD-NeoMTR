package com.Nanbin.Registry.RegBlock.Escalator;

import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Registry.NanbinRegistry;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.block.BlockEscalatorBase;
import mtr.block.BlockEscalatorSide;
import mtr.block.BlockEscalatorStep;
import mtr.block.IBlock;
import mtr.item.ItemPSDAPGBase;
import mtr.mappings.BlockDirectionalMapper;
import mtr.packet.PacketTrainDataGuiServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class FacilityContent {
    private FacilityContent() {}

    private static final BrandNewEpicRegistryObject<Item> ESCALATOR = new BrandNewEpicRegistryObject<>(key ->
            new EscalatorItem(new Item.Properties().setId(key)));
    private static final BrandNewEpicRegistryObject<Block> STEP = new BrandNewEpicRegistryObject<>(key ->
            new BlockEscalatorStep(BlockBehaviour.Properties.of().setId(key)) {
                @Override public Item asItem() { return ESCALATOR.get(); }
            });
    private static final BrandNewEpicRegistryObject<Block> SIDE = new BrandNewEpicRegistryObject<>(key ->
            new BlockEscalatorSide(BlockBehaviour.Properties.of().setId(key)) {
                @Override public Item asItem() { return ESCALATOR.get(); }
            });

    public static void register() {
        panel("behavioral_block", Profile.STRAIGHT);
        panel("behavioral_block_90", Profile.CORNER);
        panel("logo", Profile.PAPER);
        panel("crt_logo", Profile.LOGO);
        panel("crt_lift_tips", Profile.PAPER);
        panel("crt_lift_tips_2", Profile.PAPER);
        panel("crt_lift_tips_3", Profile.PAPER);
        panel("crt_rigid_catenary_1", Profile.CATENARY);
        NanbinRegistry.registerBlock("crt_escalator_step", STEP);
        NanbinRegistry.registerBlock("crt_escalator_side", SIDE);
        NanbinRegistry.registerItem("crt_escalator", ESCALATOR, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("phone", new BrandNewEpicRegistryObject<>(key ->
                new Phone(new Item.Properties().setId(key).stacksTo(1))), CreativeModeTabs.CORE);
    }

    private enum Profile { STRAIGHT, CORNER, PAPER, LOGO, CATENARY }

    private static void panel(String id, Profile profile) {
        BrandNewEpicRegistryObject<Block> block = new BrandNewEpicRegistryObject<>(key -> {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().setId(key).noOcclusion().dynamicShape();
            if (profile != Profile.PAPER) {
                props.requiresCorrectToolForDrops().mapColor(profile == Profile.LOGO || profile == Profile.CATENARY ? MapColor.METAL : MapColor.STONE);
            }
            if (profile == Profile.LOGO) props.lightLevel(state -> 10);
            return new Panel(props, profile);
        });
        NanbinRegistry.registerBlock(id, block);
        NanbinRegistry.registerBlockItem(id, block, ItemsGroup.CITY_BUILDING_BLOCKS);
    }

    private static final class Panel extends BlockDirectionalMapper {
        private final Profile profile;

        public Panel(Properties properties, Profile profile) {
            super(properties);
            this.profile = profile;
        }

        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            Direction direction = state.getValue(FACING);
            return switch (profile) {
                case STRAIGHT -> IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 16, 5, direction);
                case CORNER -> Shapes.or(
                        IBlock.getVoxelShapeByDirection(0, 12, 0, 16, 16, 7, direction),
                        IBlock.getVoxelShapeByDirection(0, 0, 4, 4, 12, 16, direction),
                        IBlock.getVoxelShapeByDirection(0, 12, 7, 7, 16, 16, direction),
                        IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 12, 4, direction));
                case PAPER -> IBlock.getVoxelShapeByDirection(0, 0, 0.02, 16, 16, 0.12, direction);
                case LOGO -> IBlock.getVoxelShapeByDirection(-7, 0, 5, 23, 28, 11, direction);
                case CATENARY -> IBlock.getVoxelShapeByDirection(0, 0, 7, 16, 2, 9, direction);
            };
        }
    }

    private static final class Phone extends Item {
        public Phone(Properties properties) { super(properties); }

        @Override public InteractionResult use(Level world, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer serverPlayer) {
                PacketTrainDataGuiServer.openTicketMachineScreenS2C(world, serverPlayer);
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static final class EscalatorItem extends Item {
        public EscalatorItem(Properties properties) { super(properties); }

        @Override public InteractionResult useOn(UseOnContext context) {
            if (ItemPSDAPGBase.blocksNotReplaceable(context, 2, 2, null)) return InteractionResult.FAIL;
            Level world = context.getLevel();
            Direction facing = context.getHorizontalDirection();
            BlockPos left = context.getClickedPos().relative(context.getClickedFace());
            // Use the same footprint as MTR's 2x2 replaceability check, not the untested block behind it.
            BlockPos right = left.relative(facing.getClockWise());
            if (world.isOutsideBuildHeight(left) || world.isOutsideBuildHeight(left.above()) ||
                    !world.getWorldBorder().isWithinBounds(left) || !world.getWorldBorder().isWithinBounds(right)) {
                return InteractionResult.FAIL;
            }
            BlockState front = world.getBlockState(left.relative(facing));
            if (front.getBlock() instanceof BlockEscalatorBase && front.getValue(BlockEscalatorBase.FACING) == facing.getOpposite()) {
                facing = facing.getOpposite();
                BlockPos swap = left;
                left = right;
                right = swap;
            }
            if (!world.isClientSide()) {
                placePair(world, STEP.get(), left, right, facing);
                placePair(world, SIDE.get(), left.above(), right.above(), facing);
                if (context.getPlayer() == null || !context.getPlayer().isCreative()) context.getItemInHand().shrink(1);
            }
            return InteractionResult.SUCCESS;
        }

        private static void placePair(Level level, Block block, BlockPos left, BlockPos right, Direction facing) {
            BlockState state = block.defaultBlockState().setValue(BlockEscalatorBase.FACING, facing);
            level.setBlockAndUpdate(left, state.setValue(IBlock.SIDE, IBlock.EnumSide.LEFT));
            level.setBlockAndUpdate(right, state.setValue(IBlock.SIDE, IBlock.EnumSide.RIGHT));
        }
    }
}

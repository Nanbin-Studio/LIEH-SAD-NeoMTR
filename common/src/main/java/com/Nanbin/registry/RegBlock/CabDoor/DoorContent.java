package com.Nanbin.Registry.RegBlock.CabDoor;

import com.Nanbin.Init;
import com.Nanbin.Registry.NanbinRegistry;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.Registry;
import mtr.RegistryObject;
import mtr.block.*;
import mtr.item.ItemPSDAPGBase;
import mtr.item.ItemPSDAPGBase.EnumPSDAPGItem;
import mtr.item.ItemPSDAPGBase.EnumPSDAPGType;
import mtr.mappings.BlockDirectionalMapper;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.function.Function;
import com.Nanbin.Registry.RegBlock.CabDoor.BlockCabDoor;
import com.Nanbin.Registry.RegBlock.BlockNumberedDoor;

/** Uses the same door entity base as MTR, so trains can drive both variants. */
public final class DoorContent {
    private static final BrandNewEpicRegistryObject<Block> TOP = new BrandNewEpicRegistryObject<>(key -> new Top(Properties.of().setId(key)));
    public static final RegistryObject<BlockEntityType<BlockPSDTop.TileEntityPSDTop>> TOP_TYPE = new RegistryObject<>(() -> Registry.getBlockEntityType(DoorContent::newTop, TOP.get()));
    public static final Family APG1 = new Family("apg", 1);
    public static final Family APG2 = new Family("apg", 2);
    public static final Family PSD = new Family("psd", 1);
    private static final CreativeModeTabs.Wrapper TAB = com.Nanbin.ItemsGroup.ItemsGroup.USING_STATION_BUILDING_BLOCKS;

    public static void register() {
        NanbinRegistry.registerBlock("crt_psd_top_1", TOP);
        APG1.register();
        APG2.register();
        PSD.register();
        NanbinRegistry.registerBlockItem("crt_psd_top_1", TOP, TAB);
        NanbinRegistry.registerBlockEntityType("crt_psd_top_1", TOP_TYPE);
        for (String name : new String[]{"crt_apg_cab_door_new", "crt_apg_cab_door_old", "crt_psd_cab_door", "ordinary_psd_cab_door"}) {
            simple(name, p -> new BlockCabDoor(p, name.startsWith("crt_apg_")));
        }
        simple("crt_apg_cab_fence_old", p -> new BlockCabDoor.Fence(p, false));
        simple("crt_apg_cab_fence_old_connect", p -> new BlockCabDoor.Fence(p, true));
        simple("psd_top", p -> new Cap(p.lightLevel(s -> 10)));
        for (String legacy : new String[]{"crt_psd_top", "crt_psd_top_connect"}) {
            NanbinRegistry.registerBlock(legacy, new BrandNewEpicRegistryObject<>(k -> new Cap(Properties.of().setId(k).noOcclusion())));
        }
    }

    private static void simple(String name, Function<Properties, Block> factory) {
        BrandNewEpicRegistryObject<Block> block = new BrandNewEpicRegistryObject<>(k -> factory.apply(Properties.of().setId(k).strength(2).noOcclusion()));
        NanbinRegistry.registerBlock(name, block);
        NanbinRegistry.registerBlockItem(name, block, TAB);
    }

    public static final class Family {
        public final boolean apg;
        public final String prefix, suffix;
        public final BrandNewEpicRegistryObject<Block> door;
        public final RegistryObject<BlockEntityType<DoorEntity>> type;
        public BrandNewEpicRegistryObject<Item> item;

        public Family(String kind, int version) {
            prefix = "crt_" + kind + "_";
            suffix = "_" + version;
            apg = kind.equals("apg");
            door = new BrandNewEpicRegistryObject<>(key -> {
                Properties properties = Properties.of().setId(key);
                if (apg) return new BlockNumberedDoor(properties) {
                    @Override public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) { return entity(pos, state); }
                    @Override public Item asItem() { return associated(this); }
                };
                return new BlockPSDDoor(properties, 0) {
                    @Override public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) { return entity(pos, state); }
                    @Override public Item asItem() { return associated(this); }
                };
            });
            type = new RegistryObject<>(() -> Registry.getBlockEntityType(this::entity, door.get()));
        }

        public DoorEntity entity(BlockPos pos, BlockState state) { return new DoorEntity(type.get(), pos, state); }

        public void register() {
            item = part("door", door, EnumPSDAPGItem.PSD_APG_DOOR);
            NanbinRegistry.registerBlockEntityType(prefix + "door" + suffix, type);
            part("glass", new BrandNewEpicRegistryObject<>(k -> {
                Properties p = Properties.of().setId(k);
                return apg ? new LowGlass(p) : new BlockPSDGlass(p, 0) {
                    @Override public Item asItem() { return associated(this); }
                };
            }), EnumPSDAPGItem.PSD_APG_GLASS);
            part("glass_end", new BrandNewEpicRegistryObject<>(k -> {
                Properties p = Properties.of().setId(k);
                return apg ? new BlockNumberedDoor.End(p) {
                    @Override public Item asItem() { return associated(this); }
                } : new BlockPSDGlassEnd(p, 0) {
                    @Override public Item asItem() { return associated(this); }
                };
            }), EnumPSDAPGItem.PSD_APG_GLASS_END);
        }

        private BrandNewEpicRegistryObject<Item> part(String part, BrandNewEpicRegistryObject<Block> block, EnumPSDAPGItem kind) {
            String name = prefix + part + suffix;
            NanbinRegistry.registerBlock(name, block);
            BrandNewEpicRegistryObject<Item> object = new BrandNewEpicRegistryObject<>(k -> new ItemPSDAPGBase(new Item.Properties().setId(k), kind, apg ? EnumPSDAPGType.APG : EnumPSDAPGType.PSD_1) {
                @Override protected BlockState getBlockStateFromItem() { return block.get().defaultBlockState(); }
                @Override protected BlockState getTopState(Level world, BlockPos pos) {
                    return TOP.get().withPropertiesOf(super.getTopState(world, pos));
                }
            });
            if (kind == EnumPSDAPGItem.PSD_APG_DOOR) item = object;
            NanbinRegistry.registerItem(name, object, TAB);
            return object;
        }
    }

    private static Item associated(Block block) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block));
    }

    public static final class DoorEntity extends BlockPSDAPGDoorBase.TileEntityPSDAPGDoorBase {
        public DoorEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }
    }

    public static final class LowGlass extends BlockNumberedDoor.Glass {
        public LowGlass(Properties p) { super(p); }
        @Override public Item asItem() { return associated(this); }
    }

    private static BlockPSDTop.TileEntityPSDTop newTop(BlockPos pos, BlockState state) {
        return new BlockPSDTop.TileEntityPSDTop(TOP_TYPE.get(), pos, state);
    }

    private static final class Top extends BlockPSDTop {
        public Top(Properties p) { super(p); }
        @Override public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) { return newTop(pos, state); }
        @Override public Item asItem() { return Item.byBlock(this); }
    }

    private static final class Cap extends BlockDirectionalMapper {
        public Cap(Properties p) { super(p); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()); }
    }
}

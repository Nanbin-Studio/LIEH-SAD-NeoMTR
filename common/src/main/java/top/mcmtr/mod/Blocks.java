package top.mcmtr.mod;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import top.mcmtr.Constants;
import top.mcmtr.loader.MSDRegistry;
import top.mcmtr.mod.blocks.*;
import top.mcmtr.mod.blocks.old.*;

public class Blocks {

	private static BlockBehaviour.Properties createProperties(ResourceKey<Block> resourceKey) {
		return BlockBehaviour.Properties.of().setId(resourceKey).strength(2).requiresCorrectToolForDrops();
	}

	private static BlockBehaviour.Properties createProperties(ResourceKey<Block> resourceKey, int lightLevel) {
		return createProperties(resourceKey).lightLevel(state -> lightLevel);
	}

	public static final BrandNewEpicRegistryObject<Block> NEW_CATENARY_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryNode(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> RIGID_CATENARY_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockRigidCatenaryNode(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_LONG = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_LONG_TOP = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_TOP));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_SHORT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_SHORT_TOP = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_TOP));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_LONG_COUNTERWEIGHT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT_MIRROR));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_SHORT_COUNTERWEIGHT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCatenaryWithModel(createProperties(resourceKey).noOcclusion(), BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT_MIRROR));

	public static final BrandNewEpicRegistryObject<Block> CATENARY_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_POLE_TOP_MIDDLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_POLE_TOP_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_RACK_BOTH_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_RACK_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_RACK_POLE_BOTH_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_RACK_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_RACK = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldShortCatenaryNode(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SHORT_CATENARY_NODE_STYLE_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldShortCatenaryNodeStyle2(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_BOTH_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_POLE_BOTH_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_RACK_1 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldCatenaryNode(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> CATENARY_NODE_STYLE_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldCatenaryNodeStyle2(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> ELECTRIC_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldElectricNode(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> ELECTRIC_POLE_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> ELECTRIC_POLE_ANOTHER_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldDecorationRack(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> ELECTRIC_POLE_TOP_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldElectricPole(createProperties(resourceKey).noOcclusion(), false));
	public static final BrandNewEpicRegistryObject<Block> ELECTRIC_POLE_TOP_BOTH_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldElectricPole(createProperties(resourceKey).noOcclusion(), true));

	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_2_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 2, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_2_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 2, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_3_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 3, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_3_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 3, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_4_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 4, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_4_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 4, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_5_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 5, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_5_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 5, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_6_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 6, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_6_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 6, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_7_EVEN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 7, false));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_7_ODD = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 7, true));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySignPole(createProperties(resourceKey).noOcclusion()));

	public static final BrandNewEpicRegistryObject<Block> YUUNI_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYuuniPIDS(createProperties(resourceKey, 5).noOcclusion(), 2));
	public static final BrandNewEpicRegistryObject<Block> YUUNI_2_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYuuniPIDS(createProperties(resourceKey, 5).noOcclusion(), 1));
	public static final BrandNewEpicRegistryObject<Block> YUUNI_PIDS_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYuuniPIDSPole(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_4_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanotePIDS(createProperties(resourceKey, 5).noOcclusion(), 4));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_5_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanotePIDS(createProperties(resourceKey, 5).noOcclusion(), 5));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_6_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanotePIDS(createProperties(resourceKey, 5).noOcclusion(), 6));
	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_7_PIDS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanotePIDS(createProperties(resourceKey, 5).noOcclusion(), 7));
	public static final BrandNewEpicRegistryObject<Block> YUUNI_TICKET = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYuuniTicket(createProperties(resourceKey, 5).noOcclusion()));

	public static final BrandNewEpicRegistryObject<Block> YAMANOTE_RAILWAY_SIGN_MIDDLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockYamanoteRailwaySign(createProperties(resourceKey, 15), 0, false));
	public static final BrandNewEpicRegistryObject<Block> STANDING_SIGN = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockStandingSign(createProperties(resourceKey, 8).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> STANDING_SIGN_1 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockStandingSign1(createProperties(resourceKey, 8).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> STANDING_SIGN_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockStandingSignPole(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> SURVEILLANCE_CAMERAS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockSurveillanceCameras(createProperties(resourceKey, 5).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> HALL_SEAT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockHallSeat(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_BOOK = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationBook(createProperties(resourceKey, 2).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_CEILING = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationCeiling(createProperties(resourceKey, 3).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_CEILING_LIGHT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationCeilingLight(createProperties(resourceKey, 15).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_FLOOR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationFloor(createProperties(resourceKey)));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_PC = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationPC(createProperties(resourceKey)));
	public static final BrandNewEpicRegistryObject<Block> DECORATION_STAIR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDecorationStair(createProperties(resourceKey)));
	public static final BrandNewEpicRegistryObject<Block> DISPLAY_BOARD_HORIZONTALLY = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDisplayBoardHorizontally(createProperties(resourceKey, 5)));
	public static final BrandNewEpicRegistryObject<Block> DISPLAY_BOARD_VERTICALLY = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockDisplayBoardVertically(createProperties(resourceKey, 5)));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_FLAT = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockRailingStair(createProperties(resourceKey).noOcclusion(), false));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_FLAT_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockRailingStair(createProperties(resourceKey).noOcclusion(), true));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockRailingStair(createProperties(resourceKey).noOcclusion(), false));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockRailingStair(createProperties(resourceKey).noOcclusion(), true));

	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_START = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 1, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 2, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_END = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 3, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_CORNER = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 4, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_CORNER_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 5, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_START_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 1, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 2, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_END_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 3, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_CORNER_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 4, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_CORNER_MIRROR_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 5, 0));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_1 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 1, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 2, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_3 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 3, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_4 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 4, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_5 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), false, 5, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR_1 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 1, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR_2 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 2, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR_3 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 3, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR_4 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 4, 1));
	public static final BrandNewEpicRegistryObject<Block> RAILING_STAIR_GLASS_MIRROR_5 = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldRailingStair(createProperties(resourceKey).noOcclusion(), true, 5, 1));

	public static final BrandNewEpicRegistryObject<Block> SURVEILLANCE_CAMERAS_WALL = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockSurveillanceCameras(createProperties(resourceKey, 5).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> HALL_SEAT_SIDE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockHallSeat(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> HALL_SEAT_SIDE_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockHallSeat(createProperties(resourceKey).noOcclusion()));
	public static final BrandNewEpicRegistryObject<Block> TRANS_CATENARY_NODE = new BrandNewEpicRegistryObject<>(resourceKey -> new BlockOldTransCatenaryNode(createProperties(resourceKey).noOcclusion()));

	public static void register() {
		Constants.LOGGER.info("Registering MTR Station Decoration blocks");

		MSDRegistry.registerBlockAndItem("new_catenary_node", NEW_CATENARY_NODE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("rigid_catenary_node", RIGID_CATENARY_NODE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_long", CATENARY_WITH_LONG, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_long_top", CATENARY_WITH_LONG_TOP, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_short", CATENARY_WITH_SHORT, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_short_top", CATENARY_WITH_SHORT_TOP, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_long_counterweight", CATENARY_WITH_LONG_COUNTERWEIGHT, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_long_counterweight_mirror", CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_short_counterweight", CATENARY_WITH_SHORT_COUNTERWEIGHT, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_with_short_counterweight_mirror", CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR, CreativeModeTabs.EXTERNAL);

		MSDRegistry.registerBlockAndItem("catenary_pole", CATENARY_POLE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_pole_top_middle", CATENARY_POLE_TOP_MIDDLE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_pole_top_side", CATENARY_POLE_TOP_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_rack_both_side", SHORT_CATENARY_RACK_BOTH_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_rack_side", SHORT_CATENARY_RACK_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_rack_pole_both_side", SHORT_CATENARY_RACK_POLE_BOTH_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_rack_pole", SHORT_CATENARY_RACK_POLE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_rack", SHORT_CATENARY_RACK, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_node", SHORT_CATENARY_NODE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("short_catenary_node_style_2", SHORT_CATENARY_NODE_STYLE_2, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_both_side", CATENARY_RACK_BOTH_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_side", CATENARY_RACK_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_pole_both_side", CATENARY_RACK_POLE_BOTH_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_pole", CATENARY_RACK_POLE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_2", CATENARY_RACK_2, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_rack_1", CATENARY_RACK_1, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_node", CATENARY_NODE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("catenary_node_style_2", CATENARY_NODE_STYLE_2, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("electric_node", ELECTRIC_NODE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("electric_pole_side", ELECTRIC_POLE_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("electric_pole_another_side", ELECTRIC_POLE_ANOTHER_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("electric_pole_top_side", ELECTRIC_POLE_TOP_SIDE, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerBlockAndItem("electric_pole_top_both_side", ELECTRIC_POLE_TOP_BOTH_SIDE, CreativeModeTabs.EXTERNAL);

		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_2_even", YAMANOTE_RAILWAY_SIGN_2_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_2_odd", YAMANOTE_RAILWAY_SIGN_2_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_3_even", YAMANOTE_RAILWAY_SIGN_3_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_3_odd", YAMANOTE_RAILWAY_SIGN_3_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_4_even", YAMANOTE_RAILWAY_SIGN_4_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_4_odd", YAMANOTE_RAILWAY_SIGN_4_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_5_even", YAMANOTE_RAILWAY_SIGN_5_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_5_odd", YAMANOTE_RAILWAY_SIGN_5_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_6_even", YAMANOTE_RAILWAY_SIGN_6_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_6_odd", YAMANOTE_RAILWAY_SIGN_6_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_7_even", YAMANOTE_RAILWAY_SIGN_7_EVEN, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_7_odd", YAMANOTE_RAILWAY_SIGN_7_ODD, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_railway_sign_pole", YAMANOTE_RAILWAY_SIGN_POLE, CreativeModeTabs.STATION);

		MSDRegistry.registerBlockAndItem("yuuni_pids", YUUNI_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yuuni_2_pids", YUUNI_2_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yuuni_pids_pole", YUUNI_PIDS_POLE, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_4_pids", YAMANOTE_4_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_5_pids", YAMANOTE_5_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_6_pids", YAMANOTE_6_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yamanote_7_pids", YAMANOTE_7_PIDS, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("yuuni_ticket", YUUNI_TICKET, CreativeModeTabs.STATION);

		MSDRegistry.registerBlock("yamanote_railway_sign_middle", YAMANOTE_RAILWAY_SIGN_MIDDLE);
		MSDRegistry.registerBlock("yuuni_standing_sign", STANDING_SIGN);
		MSDRegistry.registerBlock("yuuni_standing_sign_1", STANDING_SIGN_1);
		MSDRegistry.registerBlock("yuuni_standing_sign_pole", STANDING_SIGN_POLE);
		MSDRegistry.registerBlock("surveillance_cameras", SURVEILLANCE_CAMERAS);
		MSDRegistry.registerBlock("hall_seat_middle", HALL_SEAT);
		MSDRegistry.registerBlock("decoration_book", DECORATION_BOOK);
		MSDRegistry.registerBlock("decoration_ceiling", DECORATION_CEILING);
		MSDRegistry.registerBlock("decoration_ceiling_light", DECORATION_CEILING_LIGHT);
		MSDRegistry.registerBlock("decoration_floor", DECORATION_FLOOR);
		MSDRegistry.registerBlock("decoration_pc", DECORATION_PC);
		MSDRegistry.registerBlock("decoration_stair", DECORATION_STAIR);
		MSDRegistry.registerBlock("display_board_horizontal", DISPLAY_BOARD_HORIZONTALLY);
		MSDRegistry.registerBlock("display_board_vertically", DISPLAY_BOARD_VERTICALLY);
		MSDRegistry.registerBlock("railing_stair_flat", RAILING_STAIR_FLAT);
		MSDRegistry.registerBlock("railing_stair_flat_mirror", RAILING_STAIR_FLAT_MIRROR);
		MSDRegistry.registerBlock("railing_stair_glass", RAILING_STAIR_GLASS);
		MSDRegistry.registerBlock("railing_stair_glass_mirror", RAILING_STAIR_GLASS_MIRROR);

		MSDRegistry.registerBlockAndItem("railing_stair_start", RAILING_STAIR_START, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair", RAILING_STAIR, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_end", RAILING_STAIR_END, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_corner", RAILING_STAIR_CORNER, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_corner_2", RAILING_STAIR_CORNER_2, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_start_mirror", RAILING_STAIR_START_MIRROR, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_mirror", RAILING_STAIR_MIRROR, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_end_mirror", RAILING_STAIR_END_MIRROR, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_corner_mirror", RAILING_STAIR_CORNER_MIRROR, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_corner_mirror_2", RAILING_STAIR_CORNER_MIRROR_2, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_1", RAILING_STAIR_GLASS_1, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_2", RAILING_STAIR_GLASS_2, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_3", RAILING_STAIR_GLASS_3, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_4", RAILING_STAIR_GLASS_4, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_5", RAILING_STAIR_GLASS_5, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_mirror_1", RAILING_STAIR_GLASS_MIRROR_1, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_mirror_2", RAILING_STAIR_GLASS_MIRROR_2, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_mirror_3", RAILING_STAIR_GLASS_MIRROR_3, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_mirror_4", RAILING_STAIR_GLASS_MIRROR_4, CreativeModeTabs.STATION);
		MSDRegistry.registerBlockAndItem("railing_stair_glass_mirror_5", RAILING_STAIR_GLASS_MIRROR_5, CreativeModeTabs.STATION);

		MSDRegistry.registerBlock("surveillance_cameras_wall", SURVEILLANCE_CAMERAS_WALL);
		MSDRegistry.registerBlock("hall_seat_side", HALL_SEAT_SIDE);
		MSDRegistry.registerBlock("hall_seat_side_mirror", HALL_SEAT_SIDE_MIRROR);
		MSDRegistry.registerBlock("trans_catenary_node", TRANS_CATENARY_NODE);
	}
}

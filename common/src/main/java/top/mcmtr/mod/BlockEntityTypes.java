package top.mcmtr.mod;

import mtr.Registry;
import mtr.RegistryObject;
import net.minecraft.world.level.block.entity.BlockEntityType;
import top.mcmtr.Constants;
import top.mcmtr.loader.MSDRegistry;
import top.mcmtr.mod.blocks.BlockCatenaryNode;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;
import top.mcmtr.mod.blocks.BlockRigidCatenaryNode;
import top.mcmtr.mod.blocks.BlockStandingSign;
import top.mcmtr.mod.blocks.BlockStandingSign1;
import top.mcmtr.mod.blocks.BlockYamanotePIDS;
import top.mcmtr.mod.blocks.BlockYamanoteRailwaySign;
import top.mcmtr.mod.blocks.BlockYuuniPIDS;
import top.mcmtr.mod.blocks.old.BlockOldCatenaryNode;
import top.mcmtr.mod.blocks.old.BlockOldCatenaryNodeStyle2;
import top.mcmtr.mod.blocks.old.BlockOldElectricNode;
import top.mcmtr.mod.blocks.old.BlockOldShortCatenaryNode;
import top.mcmtr.mod.blocks.old.BlockOldShortCatenaryNodeStyle2;
import top.mcmtr.mod.blocks.old.BlockOldTransCatenaryNode;

public class BlockEntityTypes {

	public static final RegistryObject<BlockEntityType<BlockCatenaryNode.BlockCatenaryNodeEntity>> NEW_CATENARY_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockCatenaryNode.BlockCatenaryNodeEntity::new, Blocks.NEW_CATENARY_NODE.get()));
	public static final RegistryObject<BlockEntityType<BlockRigidCatenaryNode.BlockRigidCatenaryNodeEntity>> RIGID_CATENARY_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockRigidCatenaryNode.BlockRigidCatenaryNodeEntity::new, Blocks.RIGID_CATENARY_NODE.get()));

	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_LONG = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG, pos, state), Blocks.CATENARY_WITH_LONG.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_LONG_TOP = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_TOP, pos, state), Blocks.CATENARY_WITH_LONG_TOP.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_SHORT = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT, pos, state), Blocks.CATENARY_WITH_SHORT.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_SHORT_TOP = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_TOP, pos, state), Blocks.CATENARY_WITH_SHORT_TOP.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_LONG_COUNTERWEIGHT = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT, pos, state), Blocks.CATENARY_WITH_LONG_COUNTERWEIGHT.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT_MIRROR, pos, state), Blocks.CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_SHORT_COUNTERWEIGHT = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT, pos, state), Blocks.CATENARY_WITH_SHORT_COUNTERWEIGHT.get()));
	public static final RegistryObject<BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockCatenaryWithModel.BlockCatenaryWithModelEntity(BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT_MIRROR, pos, state), Blocks.CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR.get()));

	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_2_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(2, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_2_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_2_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(2, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_2_ODD.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_3_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(3, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_3_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_3_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(3, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_3_ODD.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_4_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(4, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_4_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_4_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(4, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_4_ODD.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_5_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(5, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_5_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_5_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(5, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_5_ODD.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_6_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(6, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_6_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_6_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(6, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_6_ODD.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_7_EVEN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(7, false, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_7_EVEN.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity>> YAMANOTE_RAILWAY_SIGN_ENTITY_7_ODD = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity(7, true, pos, state), Blocks.YAMANOTE_RAILWAY_SIGN_7_ODD.get()));

	public static final RegistryObject<BlockEntityType<BlockYuuniPIDS.BlockYuuniPIDSEntity>> YUUNI_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYuuniPIDS.BlockYuuniPIDSEntity(2, pos, state), Blocks.YUUNI_PIDS.get()));
	public static final RegistryObject<BlockEntityType<BlockYuuniPIDS.BlockYuuniPIDSEntity>> YUUNI_2_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYuuniPIDS.BlockYuuniPIDSEntity(1, pos, state), Blocks.YUUNI_2_PIDS.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanotePIDS.BlockYamanotePIDSEntity>> YAMANOTE_4_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanotePIDS.BlockYamanotePIDSEntity(4, pos, state), Blocks.YAMANOTE_4_PIDS.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanotePIDS.BlockYamanotePIDSEntity>> YAMANOTE_5_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanotePIDS.BlockYamanotePIDSEntity(5, pos, state), Blocks.YAMANOTE_5_PIDS.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanotePIDS.BlockYamanotePIDSEntity>> YAMANOTE_6_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanotePIDS.BlockYamanotePIDSEntity(6, pos, state), Blocks.YAMANOTE_6_PIDS.get()));
	public static final RegistryObject<BlockEntityType<BlockYamanotePIDS.BlockYamanotePIDSEntity>> YAMANOTE_7_PIDS = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockYamanotePIDS.BlockYamanotePIDSEntity(7, pos, state), Blocks.YAMANOTE_7_PIDS.get()));

	public static final RegistryObject<BlockEntityType<BlockStandingSign.BlockStandingSignEntity>> STANDING_SIGN = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockStandingSign.BlockStandingSignEntity(pos, state, 3), Blocks.STANDING_SIGN.get()));
	public static final RegistryObject<BlockEntityType<BlockStandingSign1.BlockStandingSign1Entity>> STANDING_SIGN_1 = new RegistryObject<>(() -> Registry.getBlockEntityType((pos, state) -> new BlockStandingSign1.BlockStandingSign1Entity(pos, state, 1), Blocks.STANDING_SIGN_1.get()));

	public static final RegistryObject<BlockEntityType<BlockOldCatenaryNode.BlockOldCatenaryNodeEntity>> CATENARY_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldCatenaryNode.BlockOldCatenaryNodeEntity::new, Blocks.CATENARY_NODE.get()));
	public static final RegistryObject<BlockEntityType<BlockOldCatenaryNodeStyle2.BlockOldCatenaryNodeStyle2Entity>> CATENARY_NODE_STYLE_2 = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldCatenaryNodeStyle2.BlockOldCatenaryNodeStyle2Entity::new, Blocks.CATENARY_NODE_STYLE_2.get()));
	public static final RegistryObject<BlockEntityType<BlockOldShortCatenaryNode.BlockOldShortCatenaryNodeEntity>> SHORT_CATENARY_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldShortCatenaryNode.BlockOldShortCatenaryNodeEntity::new, Blocks.SHORT_CATENARY_NODE.get()));
	public static final RegistryObject<BlockEntityType<BlockOldShortCatenaryNodeStyle2.BlockOldShortCatenaryNodeStyle2Entity>> SHORT_CATENARY_NODE_STYLE_2 = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldShortCatenaryNodeStyle2.BlockOldShortCatenaryNodeStyle2Entity::new, Blocks.SHORT_CATENARY_NODE_STYLE_2.get()));
	public static final RegistryObject<BlockEntityType<BlockOldElectricNode.BlockOldElectricNodeEntity>> ELECTRIC_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldElectricNode.BlockOldElectricNodeEntity::new, Blocks.ELECTRIC_NODE.get()));
	public static final RegistryObject<BlockEntityType<BlockOldTransCatenaryNode.BlockOldTransCatenaryNodeEntity>> TRANS_CATENARY_NODE = new RegistryObject<>(() -> Registry.getBlockEntityType(BlockOldTransCatenaryNode.BlockOldTransCatenaryNodeEntity::new, Blocks.TRANS_CATENARY_NODE.get()));

	public static void register() {
		Constants.LOGGER.info("Registering MTR Station Decoration block entity types");

		MSDRegistry.registerBlockEntityType("new_catenary_node", NEW_CATENARY_NODE);
		MSDRegistry.registerBlockEntityType("rigid_catenary_node", RIGID_CATENARY_NODE);

		MSDRegistry.registerBlockEntityType("catenary_with_long", CATENARY_WITH_LONG);
		MSDRegistry.registerBlockEntityType("catenary_with_long_top", CATENARY_WITH_LONG_TOP);
		MSDRegistry.registerBlockEntityType("catenary_with_short", CATENARY_WITH_SHORT);
		MSDRegistry.registerBlockEntityType("catenary_with_short_top", CATENARY_WITH_SHORT_TOP);
		MSDRegistry.registerBlockEntityType("catenary_with_long_counterweight", CATENARY_WITH_LONG_COUNTERWEIGHT);
		MSDRegistry.registerBlockEntityType("catenary_with_long_counterweight_mirror", CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR);
		MSDRegistry.registerBlockEntityType("catenary_with_short_counterweight", CATENARY_WITH_SHORT_COUNTERWEIGHT);
		MSDRegistry.registerBlockEntityType("catenary_with_short_counterweight_mirror", CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR);

		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_2_even", YAMANOTE_RAILWAY_SIGN_ENTITY_2_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_2_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_2_ODD);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_3_even", YAMANOTE_RAILWAY_SIGN_ENTITY_3_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_3_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_3_ODD);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_4_even", YAMANOTE_RAILWAY_SIGN_ENTITY_4_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_4_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_4_ODD);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_5_even", YAMANOTE_RAILWAY_SIGN_ENTITY_5_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_5_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_5_ODD);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_6_even", YAMANOTE_RAILWAY_SIGN_ENTITY_6_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_6_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_6_ODD);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_7_even", YAMANOTE_RAILWAY_SIGN_ENTITY_7_EVEN);
		MSDRegistry.registerBlockEntityType("yamanote_railway_sign_7_odd", YAMANOTE_RAILWAY_SIGN_ENTITY_7_ODD);

		MSDRegistry.registerBlockEntityType("yuuni_pids", YUUNI_PIDS);
		MSDRegistry.registerBlockEntityType("yuuni_2_pids", YUUNI_2_PIDS);
		MSDRegistry.registerBlockEntityType("yamanote_4_pids", YAMANOTE_4_PIDS);
		MSDRegistry.registerBlockEntityType("yamanote_5_pids", YAMANOTE_5_PIDS);
		MSDRegistry.registerBlockEntityType("yamanote_6_pids", YAMANOTE_6_PIDS);
		MSDRegistry.registerBlockEntityType("yamanote_7_pids", YAMANOTE_7_PIDS);

		MSDRegistry.registerBlockEntityType("yuuni_standing_sign", STANDING_SIGN);
		MSDRegistry.registerBlockEntityType("yuuni_standing_sign_1", STANDING_SIGN_1);

		MSDRegistry.registerBlockEntityType("catenary_node", CATENARY_NODE);
		MSDRegistry.registerBlockEntityType("catenary_node_style_2", CATENARY_NODE_STYLE_2);
		MSDRegistry.registerBlockEntityType("short_catenary_node", SHORT_CATENARY_NODE);
		MSDRegistry.registerBlockEntityType("short_catenary_node_style_2", SHORT_CATENARY_NODE_STYLE_2);
		MSDRegistry.registerBlockEntityType("electric_node", ELECTRIC_NODE);
		MSDRegistry.registerBlockEntityType("trans_catenary_node", TRANS_CATENARY_NODE);
	}
}

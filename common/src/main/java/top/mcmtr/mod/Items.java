package top.mcmtr.mod;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import top.mcmtr.Constants;
import top.mcmtr.core.data.CatenaryType;
import top.mcmtr.loader.MSDRegistry;
import top.mcmtr.mod.items.ItemCatenaryConnector;
import top.mcmtr.mod.items.ItemHold;
import top.mcmtr.mod.items.ItemModelChangeStick;
import top.mcmtr.mod.items.ItemRigidCatenaryConnector;

public class Items {

	public static final BrandNewEpicRegistryObject<Item> CATENARY_CONNECTOR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemCatenaryConnector(createProperties(resourceKey), true, CatenaryType.CATENARY));
	public static final BrandNewEpicRegistryObject<Item> ELECTRIC_CONNECTOR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemCatenaryConnector(createProperties(resourceKey), true, CatenaryType.ELECTRIC));
	public static final BrandNewEpicRegistryObject<Item> RIGID_SOFT_CATENARY_CONNECTOR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemCatenaryConnector(createProperties(resourceKey), true, CatenaryType.RIGID_SOFT_CATENARY));
	public static final BrandNewEpicRegistryObject<Item> RIGID_CATENARY_CONNECTOR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemRigidCatenaryConnector(createProperties(resourceKey), true));
	public static final BrandNewEpicRegistryObject<Item> CATENARY_REMOVER = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemCatenaryConnector(createProperties(resourceKey), false, CatenaryType.NONE));
	public static final BrandNewEpicRegistryObject<Item> RIGID_CATENARY_REMOVER = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemRigidCatenaryConnector(createProperties(resourceKey), false));

	public static final BrandNewEpicRegistryObject<Item> STANDING_SIGN = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.STANDING_SIGN.get(), createProperties(resourceKey), 2));
	public static final BrandNewEpicRegistryObject<Item> STANDING_SIGN_1 = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.STANDING_SIGN_1.get(), createProperties(resourceKey), 2));
	public static final BrandNewEpicRegistryObject<Item> STANDING_SIGN_POLE = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.STANDING_SIGN_POLE.get(), createProperties(resourceKey), 2));

	public static final BrandNewEpicRegistryObject<Item> MODEL_CHANGE_STICK = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemModelChangeStick(createProperties(resourceKey)));

	public static final BrandNewEpicRegistryObject<Item> SURVEILLANCE_CAMERAS = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.SURVEILLANCE_CAMERAS.get(), createProperties(resourceKey), 2));
	public static final BrandNewEpicRegistryObject<Item> HALL_SEAT = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.HALL_SEAT.get(), createProperties(resourceKey), 3));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_BOOK = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_BOOK.get(), createProperties(resourceKey), 2));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_CEILING = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_CEILING.get(), createProperties(resourceKey), 1));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_CEILING_LIGHT = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_CEILING_LIGHT.get(), createProperties(resourceKey), 1));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_FLOOR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_FLOOR.get(), createProperties(resourceKey), 1));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_PC = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_PC.get(), createProperties(resourceKey), 1));
	public static final BrandNewEpicRegistryObject<Item> DECORATION_STAIR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DECORATION_STAIR.get(), createProperties(resourceKey), 2));
	public static final BrandNewEpicRegistryObject<Item> DISPLAY_BOARD_HORIZONTALLY = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DISPLAY_BOARD_HORIZONTALLY.get(), createProperties(resourceKey), 6));
	public static final BrandNewEpicRegistryObject<Item> DISPLAY_BOARD_VERTICALLY = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.DISPLAY_BOARD_VERTICALLY.get(), createProperties(resourceKey), 6));
	public static final BrandNewEpicRegistryObject<Item> RAILING_STAIR_FLAT = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.RAILING_STAIR_FLAT.get(), createProperties(resourceKey, "block.msd.railing_stair"), 6));
	public static final BrandNewEpicRegistryObject<Item> RAILING_STAIR_FLAT_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.RAILING_STAIR_FLAT_MIRROR.get(), createProperties(resourceKey, "block.msd.railing_stair"), 6));
	public static final BrandNewEpicRegistryObject<Item> RAILING_STAIR_GLASS = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.RAILING_STAIR_GLASS.get(), createProperties(resourceKey, "block.msd.railing_stair"), 6));
	public static final BrandNewEpicRegistryObject<Item> RAILING_STAIR_GLASS_MIRROR = new BrandNewEpicRegistryObject<>(resourceKey -> new ItemHold(Blocks.RAILING_STAIR_GLASS_MIRROR.get(), createProperties(resourceKey, "block.msd.railing_stair"), 6));

	public static void register() {
		Constants.LOGGER.info("Registering MTR Station Decoration items");

		MSDRegistry.registerItem("catenary_connector", CATENARY_CONNECTOR, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("electric_connector", ELECTRIC_CONNECTOR, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("rigid_soft_catenary_connector", RIGID_SOFT_CATENARY_CONNECTOR, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("rigid_catenary_connector", RIGID_CATENARY_CONNECTOR, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("catenary_remover", CATENARY_REMOVER, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("rigid_catenary_remover", RIGID_CATENARY_REMOVER, CreativeModeTabs.EXTERNAL);

		MSDRegistry.registerItem("yuuni_standing_sign", STANDING_SIGN, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("yuuni_standing_sign_1", STANDING_SIGN_1, CreativeModeTabs.EXTERNAL);
		MSDRegistry.registerItem("yuuni_standing_sign_pole", STANDING_SIGN_POLE, CreativeModeTabs.EXTERNAL);

		MSDRegistry.registerItem("model_change_stick", MODEL_CHANGE_STICK, CreativeModeTabs.STATION);

		MSDRegistry.registerItem("surveillance_cameras", SURVEILLANCE_CAMERAS, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("hall_seat_middle", HALL_SEAT, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_book", DECORATION_BOOK, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_ceiling", DECORATION_CEILING, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_ceiling_light", DECORATION_CEILING_LIGHT, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_floor", DECORATION_FLOOR, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_pc", DECORATION_PC, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("decoration_stair", DECORATION_STAIR, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("display_board_horizontal", DISPLAY_BOARD_HORIZONTALLY, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("display_board_vertically", DISPLAY_BOARD_VERTICALLY, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("railing_stair_flat", RAILING_STAIR_FLAT, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("railing_stair_flat_mirror", RAILING_STAIR_FLAT_MIRROR, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("railing_stair_glass", RAILING_STAIR_GLASS, CreativeModeTabs.STATION);
		MSDRegistry.registerItem("railing_stair_glass_mirror", RAILING_STAIR_GLASS_MIRROR, CreativeModeTabs.STATION);
	}

	private static Item.Properties createProperties(ResourceKey<Item> resourceKey) {
		return new Item.Properties().setId(resourceKey).stacksTo(1);
	}

	private static Item.Properties createProperties(ResourceKey<Item> resourceKey, String descriptionId) {
		return createProperties(resourceKey).overrideDescription(descriptionId);
	}
}

package top.mcmtr.mod;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import top.mcmtr.Constants;
import top.mcmtr.loader.MSDRegistry;

import java.util.function.Supplier;

public class CreativeModeTabs {

	public static Wrapper STATION = new Wrapper(Constants.id("station"), () -> new ItemStack(Blocks.YUUNI_PIDS.get().asItem()));
	public static Wrapper EXTERNAL = new Wrapper(Constants.id("external"), () -> new ItemStack(Items.CATENARY_CONNECTOR.get()));

	public static void init() {
		Constants.LOGGER.info("Registering MTR Station Decoration creative mode tabs");
	}

	public static class Wrapper {

		public final Identifier resourceLocation;
		private final Supplier<CreativeModeTab> creativeModeTabSupplier;
		private CreativeModeTab creativeModeTab;

		public Wrapper(Identifier resourceLocation, Supplier<ItemStack> itemSupplier) {
			this.resourceLocation = resourceLocation;
			creativeModeTabSupplier = MSDRegistry.registerCreativeModeTab(resourceLocation, itemSupplier);
		}

		public CreativeModeTab get() {
			if (creativeModeTab == null) {
				creativeModeTab = creativeModeTabSupplier.get();
			}
			return creativeModeTab;
		}

		public Wrapper() {
			resourceLocation = Identifier.parse("");
			creativeModeTabSupplier = net.minecraft.world.item.CreativeModeTabs::getDefaultTab;
		}
	}
}

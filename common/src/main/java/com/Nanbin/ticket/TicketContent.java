package com.Nanbin.ticket;

import com.Nanbin.Init;
import com.Nanbin.registry.NanbinRegistry;
import mtr.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

/**
 * Entry point for Nanbin's ticketing content. Call {@link #register()} once from
 * {@code com.Nanbin.registry.NanbinContent.register()} after the existing registry content is
 * registered (own creative tab, no shared registry, tag or language files touched).
 *
 * <p>Registered content (registry namespace {@code nanbin}):</p>
 * <ul>
 *     <li>8 ticket gates: {@code crt_barrier_entrance_1/2/3}, {@code crt_barrier_exit_1/2/3},
 *     {@code nrt_barrier_entrance_1}, {@code nrt_barrier_exit_1};</li>
 *     <li>2 ticket machines: {@code crt_ticket_machine_1}, {@code crt_ticket_machine_2};</li>
 *     <li>2 status display blocks: {@code crt_ticket_display_1}, {@code crt_ticket_display_pole};</li>
 *     <li>one block item + one loot table + (where upstream had one) one recipe for each block.</li>
 * </ul>
 *
 * <p><b>Creative tab:</b> a private tab {@code nanbin:ticket_devices} built with MTR's
 * {@link CreativeModeTabs.Wrapper}; its translation key is
 * <code>itemGroup.nanbin.ticket_devices</code> (needs a lang entry outside this package).
 * Icon: {@code nanbin:crt_ticket_machine_1}.</p>
 *
 * <p>Block items are registered through the existing {@link NanbinRegistry#registerBlockItem}
 * bridge, so Fabric appends them to the tab through {@code FabricRegistryUtilities} and the
 * NeoForge bridge does the same through {@code ForgeUtilities.registerCreativeModeTab}.</p>
 */
public final class TicketContent {

	/** Dedicated creative tab for the ticketing devices (translation key {@code itemGroup.nanbin.ticket_devices}). */
	public static final CreativeModeTabs.Wrapper TICKET_DEVICES = new CreativeModeTabs.Wrapper(
			Init.id("ticket_devices"),
			() -> new ItemStack(TicketBlocks.CRT_TICKET_MACHINE_1.get())
	);

	private TicketContent() {
	}

	public static void register() {
		// 1. Blocks first: every registry object must have its resource key before an item or the
		//    creative-tab icon supplier calls get() on it.
		NanbinRegistry.registerBlock("crt_barrier_entrance_1", TicketBlocks.CRT_BARRIER_ENTRANCE_1);
		NanbinRegistry.registerBlock("crt_barrier_exit_1", TicketBlocks.CRT_BARRIER_EXIT_1);
		NanbinRegistry.registerBlock("crt_barrier_entrance_2", TicketBlocks.CRT_BARRIER_ENTRANCE_2);
		NanbinRegistry.registerBlock("crt_barrier_exit_2", TicketBlocks.CRT_BARRIER_EXIT_2);
		NanbinRegistry.registerBlock("crt_barrier_entrance_3", TicketBlocks.CRT_BARRIER_ENTRANCE_3);
		NanbinRegistry.registerBlock("crt_barrier_exit_3", TicketBlocks.CRT_BARRIER_EXIT_3);
		NanbinRegistry.registerBlock("nrt_barrier_entrance_1", TicketBlocks.NRT_BARRIER_ENTRANCE_1);
		NanbinRegistry.registerBlock("nrt_barrier_exit_1", TicketBlocks.NRT_BARRIER_EXIT_1);
		NanbinRegistry.registerBlock("crt_ticket_machine_1", TicketBlocks.CRT_TICKET_MACHINE_1);
		NanbinRegistry.registerBlock("crt_ticket_machine_2", TicketBlocks.CRT_TICKET_MACHINE_2);
		NanbinRegistry.registerBlock("crt_ticket_display_1", TicketBlocks.CRT_TICKET_DISPLAY_1);
		NanbinRegistry.registerBlock("crt_ticket_display_pole", TicketBlocks.CRT_TICKET_DISPLAY_POLE);

		// 2. Block items, appended to the dedicated nanbin:ticket_devices tab.
		NanbinRegistry.registerBlockItem("crt_barrier_entrance_1", TicketBlocks.CRT_BARRIER_ENTRANCE_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_1", TicketBlocks.CRT_BARRIER_EXIT_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_barrier_entrance_2", TicketBlocks.CRT_BARRIER_ENTRANCE_2, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_2", TicketBlocks.CRT_BARRIER_EXIT_2, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_barrier_entrance_3", TicketBlocks.CRT_BARRIER_ENTRANCE_3, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_3", TicketBlocks.CRT_BARRIER_EXIT_3, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("nrt_barrier_entrance_1", TicketBlocks.NRT_BARRIER_ENTRANCE_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("nrt_barrier_exit_1", TicketBlocks.NRT_BARRIER_EXIT_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_ticket_machine_1", TicketBlocks.CRT_TICKET_MACHINE_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_ticket_machine_2", TicketBlocks.CRT_TICKET_MACHINE_2, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_ticket_display_1", TicketBlocks.CRT_TICKET_DISPLAY_1, TICKET_DEVICES);
		NanbinRegistry.registerBlockItem("crt_ticket_display_pole", TicketBlocks.CRT_TICKET_DISPLAY_POLE, TICKET_DEVICES);

		Init.LOGGER.info("Nanbin: registered 12 ticket devices (8 barriers, 2 ticket machines, 2 displays) with block items in creative tab nanbin:ticket_devices");
	}
}

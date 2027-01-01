package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import com.Nanbin.Registry.NanbinRegistry;
import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Blocks.Blocks;

/**
 * Entry point for Nanbin's ticketing content. Call {@link #register()} once from
 * {@code com.Nanbin.NanbinContent.register()} after the existing registry content is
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
 * <p>Creative inventory membership and ordering are defined in {@link ItemsGroup}.</p>
 */
public final class TicketContent {

	private TicketContent() {
	}

	public static void register() {
		// 1. Blocks first: every registry object must have its resource key before an item or the
		//    creative-tab icon supplier calls get() on it.
		NanbinRegistry.registerBlock("crt_barrier_entrance_1", Blocks.CRT_BARRIER_ENTRANCE_1);
		NanbinRegistry.registerBlock("crt_barrier_exit_1", Blocks.CRT_BARRIER_EXIT_1);
		NanbinRegistry.registerBlock("crt_barrier_entrance_2", Blocks.CRT_BARRIER_ENTRANCE_2);
		NanbinRegistry.registerBlock("crt_barrier_exit_2", Blocks.CRT_BARRIER_EXIT_2);
		NanbinRegistry.registerBlock("crt_barrier_entrance_3", Blocks.CRT_BARRIER_ENTRANCE_3);
		NanbinRegistry.registerBlock("crt_barrier_exit_3", Blocks.CRT_BARRIER_EXIT_3);
		NanbinRegistry.registerBlock("nrt_barrier_entrance_1", Blocks.NRT_BARRIER_ENTRANCE_1);
		NanbinRegistry.registerBlock("nrt_barrier_exit_1", Blocks.NRT_BARRIER_EXIT_1);
		NanbinRegistry.registerBlock("crt_ticket_machine_1", Blocks.CRT_TICKET_MACHINE_1);
		NanbinRegistry.registerBlock("crt_ticket_machine_2", Blocks.CRT_TICKET_MACHINE_2);
		NanbinRegistry.registerBlock("crt_ticket_display_1", Blocks.CRT_TICKET_DISPLAY_1);
		NanbinRegistry.registerBlock("crt_ticket_display_pole", Blocks.CRT_TICKET_DISPLAY_POLE);

		NanbinRegistry.registerBlockItem("crt_barrier_entrance_1", Blocks.CRT_BARRIER_ENTRANCE_1, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_1", Blocks.CRT_BARRIER_EXIT_1, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_barrier_entrance_2", Blocks.CRT_BARRIER_ENTRANCE_2, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_2", Blocks.CRT_BARRIER_EXIT_2, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_barrier_entrance_3", Blocks.CRT_BARRIER_ENTRANCE_3, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_barrier_exit_3", Blocks.CRT_BARRIER_EXIT_3, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("nrt_barrier_entrance_1", Blocks.NRT_BARRIER_ENTRANCE_1, ItemsGroup.NRT);
		NanbinRegistry.registerBlockItem("nrt_barrier_exit_1", Blocks.NRT_BARRIER_EXIT_1, ItemsGroup.NRT);
		NanbinRegistry.registerBlockItem("crt_ticket_machine_1", Blocks.CRT_TICKET_MACHINE_1, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_ticket_machine_2", Blocks.CRT_TICKET_MACHINE_2, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_ticket_display_1", Blocks.CRT_TICKET_DISPLAY_1, ItemsGroup.CRT);
		NanbinRegistry.registerBlockItem("crt_ticket_display_pole", Blocks.CRT_TICKET_DISPLAY_POLE, ItemsGroup.CRT);

		Init.LOGGER.info("Nanbin: registered 12 ticket devices (8 barriers, 2 ticket machines, 2 displays)");
	}
}

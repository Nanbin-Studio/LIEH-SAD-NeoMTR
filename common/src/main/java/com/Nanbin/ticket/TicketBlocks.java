package com.Nanbin.ticket;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Registry objects for the Nanbin ticketing devices (mod id {@code nanbin}).
 *
 * <p>Registry names match upstream {@code com.Nanbin.Blocks.Blocks} 1:1:</p>
 * <ul>
 *     <li>{@code crt_barrier_entrance_1/exit_1}, {@code crt_barrier_entrance_2/exit_2},
 *     {@code crt_barrier_entrance_3/exit_3} — CRT gates for the three station styles;</li>
 *     <li>{@code nrt_barrier_entrance_1/exit_1} — NRT gates;</li>
 *     <li>{@code crt_ticket_machine_1/2} — the two CRT ticket machine models;</li>
 *     <li>{@code crt_ticket_display_1}, {@code crt_ticket_display_pole} — gate status display.</li>
 * </ul>
 *
 * <p>Properties are translated from upstream Yarn calls:
 * {@code Settings.create()} → {@link BlockBehaviour.Properties#of()},
 * {@code requiresTool()} → {@code requiresCorrectToolForDrops()},
 * {@code nonOpaque()} → {@code noOcclusion()}, {@code luminance(..)} → {@code lightLevel(..)}.
 * Every properties instance carries its registry id via {@code setId(ResourceKey)} as required by
 * 26.x. Upstream {@code MapColor.GRAY} (gates) has no direct 26.3 constant and becomes
 * {@link MapColor#STONE} (same translation as {@code NanbinBlocks} for upstream
 * {@code MapColor.STONE_GRAY}); upstream {@code MapColor.IRON_GRAY} (machines / display) becomes
 * {@link MapColor#METAL}.</p>
 */
public final class TicketBlocks {

	private TicketBlocks() {
	}

	// ---------------------------------------------------------------- barriers
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_1 = barrier(BlockCRTTicketBarrier.Style.CRT_1, true);
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_1 = barrier(BlockCRTTicketBarrier.Style.CRT_1, false);
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_2 = barrier(BlockCRTTicketBarrier.Style.CRT_2, true);
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_2 = barrier(BlockCRTTicketBarrier.Style.CRT_2, false);
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_3 = barrier(BlockCRTTicketBarrier.Style.CRT_3, true);
	public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_3 = barrier(BlockCRTTicketBarrier.Style.CRT_3, false);
	public static final BrandNewEpicRegistryObject<Block> NRT_BARRIER_ENTRANCE_1 = barrier(BlockCRTTicketBarrier.Style.NRT_1, true);
	public static final BrandNewEpicRegistryObject<Block> NRT_BARRIER_EXIT_1 = barrier(BlockCRTTicketBarrier.Style.NRT_1, false);

	// ---------------------------------------------------------- ticket machines
	public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_MACHINE_1 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketMachine(machineProperties(key)));
	public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_MACHINE_2 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketMachine(machineProperties(key)));

	// ----------------------------------------------------------- ticket display
	public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_DISPLAY_1 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketDisplay(
			BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> 5)));
	public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_DISPLAY_POLE = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketDisplayPole(
			BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).requiresCorrectToolForDrops()));

	private static BrandNewEpicRegistryObject<Block> barrier(BlockCRTTicketBarrier.Style style, boolean isEntrance) {
		return new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketBarrier(barrierProperties(key), style, isEntrance));
	}

	/** Upstream: {@code Settings.create().mapColor(MapColor.GRAY).requiresTool().strength(2.0F).luminance(state -> 5).nonOpaque()}. */
	private static BlockBehaviour.Properties barrierProperties(ResourceKey<Block> key) {
		return BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(MapColor.STONE)
				.requiresCorrectToolForDrops()
				.strength(2.0F)
				.lightLevel(state -> 5)
				.noOcclusion();
	}

	/** Upstream: {@code Settings.create().mapColor(MapColor.IRON_GRAY).requiresTool().luminance(state -> 5)}. */
	private static BlockBehaviour.Properties machineProperties(ResourceKey<Block> key) {
		return BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(MapColor.METAL)
				.requiresCorrectToolForDrops()
				.lightLevel(state -> 5);
	}
}

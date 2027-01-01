package com.Nanbin.Registry.RegBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Out-of-service ("fault") state shared by all Nanbin ticket devices.
 *
 * <p>Ported from upstream {@code com.Nanbin.Registry.RegBlock.TicketFault}: a single boolean
 * block-state property {@code fault} drives the dedicated fault models, and a per-player cooldown
 * keeps the "out of service" overlay from spamming while a player keeps touching a faulty gate.</p>
 */
public final class TicketFault {

	/** Fault state property; part of the block state so faulty devices can use their own models. */
	public static final BooleanProperty FAULT = BooleanProperty.create("fault");

	public static final String KEY_IN_USE = "tips.nanbin.ticket_fault.in_use";
	public static final String KEY_ON = "tips.nanbin.ticket_fault.on";
	public static final String KEY_OFF = "tips.nanbin.ticket_fault.off";

	/** Per-player message cooldown (game ticks) for the "device out of service" overlay. */
	private static final int MESSAGE_COOLDOWN_TICKS = 40;
	private static final Map<UUID, Long> LAST_MESSAGE_TIME = new HashMap<>();

	private TicketFault() {
	}

	public static boolean isFault(BlockState state) {
		return state.hasProperty(FAULT) && state.getValue(FAULT);
	}

	/** Tells the operator who just toggled the device whether it is now out of service. */
	public static void notifyToggle(Player player, boolean fault) {
		player.sendOverlayMessage(Component.translatable(fault ? KEY_ON : KEY_OFF).withStyle(fault ? ChatFormatting.RED : ChatFormatting.GREEN));
	}

	/** Server-side: tells the player that the device they tried to use is out of service. */
	public static void notifyInUse(Level world, Player player) {
		final long time = world.getGameTime();
		final Long lastMessageTime = LAST_MESSAGE_TIME.get(player.getUUID());
		if (lastMessageTime != null && time - lastMessageTime < MESSAGE_COOLDOWN_TICKS) {
			return;
		}
		LAST_MESSAGE_TIME.put(player.getUUID(), time);
		player.sendOverlayMessage(Component.translatable(KEY_IN_USE).withStyle(ChatFormatting.RED));
	}
}

package com.Nanbin.mapping;

import mtr.client.ClientData;
import mtr.data.IGui;
import mtr.data.RailwayData;
import mtr.data.Station;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class TicketMachineHelper {

	private TicketMachineHelper() {
	}

	public static String getCurrentStationName() {
		final LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return "";
		}
		final Station station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, player.blockPosition());
		return station == null ? "" : formatStationName(IGui.textOrUntitled(station.name));
	}

	public static String formatStationName(String name) {
		if (name == null || name.isEmpty()) {
			return "";
		}

		final StringBuilder result = new StringBuilder();
		for (final String part : name.split("\\|")) {
			if (part.isEmpty()) {
				break;
			}
			if (!result.isEmpty()) {
				result.append(' ');
			}
			result.append(part);
		}
		return result.toString();
	}
}

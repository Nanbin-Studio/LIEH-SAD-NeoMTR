package com.Nanbin.client.Screen;

import com.Nanbin.mapping.TicketMachineHelper;
import mtr.data.IGui;
import mtr.mappings.Text;
import mtr.packet.PacketTrainDataGuiClient;
import net.minecraft.client.Minecraft;
import mtr.util.UtilitiesClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

public class TicketMachineScreen extends Screen implements IGui {

	private static final Identifier WINDOW_TEXTURE = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/advancements/window.png");
	private static final Identifier ROUTE_MAP_TEXTURE = Identifier.fromNamespaceAndPath("mtr", "textures/texture/route_map.png");
	private static final Identifier RESIDENT_BAR_TEXTURE = Identifier.fromNamespaceAndPath("nanbin", "textures/gui/ticket_resident_bar.png");
	private static final Identifier EMERALD_TEXTURE = Identifier.fromNamespaceAndPath("minecraft", "textures/item/emerald.png");

	private static final int WINDOW_TEXTURE_SIZE = 256;
	private static final int ROUTE_MAP_TEXTURE_WIDTH = 400;
	private static final int ROUTE_MAP_TEXTURE_HEIGHT = 300;
	private static final int RESIDENT_BAR_TEXTURE_WIDTH = 84;
	private static final int RESIDENT_BAR_TEXTURE_HEIGHT = 113;
	private static final int EMERALD_TEXTURE_SIZE = 16;

	private static final int PANEL = WINDOW_TEXTURE_SIZE;
	private static final int PANEL_MAX_SIZE = 340;
	private static final int PANEL_MIN_SIZE = 120;
	private static final int SCREEN_MARGIN = 6;

	private static final int HEADER_LEFT = 9;
	private static final int HEADER_RIGHT = 241;
	private static final int HEADER_Y = 4;
	private static final int HEADER_GAP = 6;

	private static final int BAR_LEFT = 10;
	private static final int BAR_TOP = 19;
	private static final int BAR_RIGHT = 93;
	private static final int BAR_BOTTOM = 131;

	private static final int MAP_LEFT = 94;
	private static final int MAP_RIGHT = 243;

	private static final int BUTTON_PAD_X = 6;
	private static final int BUTTON_PAD_TOP = 6;
	private static final int BUTTON_PAD_BOTTOM = 5;
	private static final int COLUMN_GAP = 5;
	private static final int ROW_GAP = 3;
	private static final int BUTTON_COLUMNS = 2;
	private static final int BUTTON_ROWS = 4;
	private static final int COST_LABEL_HEIGHT = 5;
	private static final int COST_ICON_SIZE = 5;

	private static final int BUTTON_COUNT = BUTTON_COLUMNS * BUTTON_ROWS;
	private static final int[] ADD_AMOUNTS = {10, 20, 30, 50, 100, 150, 200, 300};
	private static final int[] EMERALD_COSTS = {1, 2, 3, 5, 10, 15, 20, 30};

	private static final int CELL_WIDTH = (BAR_RIGHT - BAR_LEFT - BUTTON_PAD_X * 2 - COLUMN_GAP * (BUTTON_COLUMNS - 1)) / BUTTON_COLUMNS;
	private static final int CELL_HEIGHT = (BAR_BOTTOM - BAR_TOP - BUTTON_PAD_TOP - BUTTON_PAD_BOTTOM - ROW_GAP * (BUTTON_ROWS - 1)) / BUTTON_ROWS;
	private static final int BUTTON_WIDTH = CELL_WIDTH;
	private static final int BUTTON_HEIGHT = CELL_HEIGHT - COST_LABEL_HEIGHT;

	private static final int COLOR_HEADER = 0xFF404040;
	private static final int COLOR_COST = 0xFFFFFFFF;
	private static final int COLOR_COST_UNAVAILABLE = 0xFFE0E6EC;

	private static final int BUTTON_FILL = 0xFFDCE9FF;
	private static final int BUTTON_FILL_HOVER = 0xFFFFFFFF;
	private static final int BUTTON_FILL_UNAVAILABLE = 0xFF202A33;
	private static final int BUTTON_BORDER = 0xFF7FA8E0;
	private static final int BUTTON_BORDER_HOVER = 0xFFFFC107;
	private static final int BUTTON_BORDER_UNAVAILABLE = 0xFF6E7B85;
	private static final int BUTTON_TEXT = 0xFF0B3D91;
	private static final int BUTTON_TEXT_UNAVAILABLE = 0xFF9AA5B1;

	private int balance;
	private int panelSize;
	private int originX;
	private int originY;

	public static Screen create(int balance) {
		return new TicketMachineScreen(balance);
	}

	public TicketMachineScreen(int balance) {
		super(Text.translatable("gui.nanbin.ticket_machine.title"));
		this.balance = balance;
	}

	public void updateBalance(int balance) {
		this.balance = balance;
	}

	private void updateLayout() {
		final int available = Math.min(width, height) - SCREEN_MARGIN * 2;
		panelSize = Math.clamp(available, PANEL_MIN_SIZE, PANEL_MAX_SIZE);
		originX = (width - panelSize) / 2;
		originY = (height - panelSize) / 2;
	}

	private float scale() {
		return (float) panelSize / PANEL;
	}

	private static int buttonX(int index) {
		return BAR_LEFT + BUTTON_PAD_X + (index % BUTTON_COLUMNS) * (CELL_WIDTH + COLUMN_GAP);
	}

	private static int buttonY(int index) {
		return BAR_TOP + BUTTON_PAD_TOP + (index / BUTTON_COLUMNS) * (CELL_HEIGHT + ROW_GAP);
	}

	private static int getEmeraldCount() {
		final var player = Minecraft.getInstance().player;
		return player == null ? 0 : player.getInventory().countItem(Items.EMERALD);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
		updateLayout();

		final float scale = scale();
		final int emeraldCount = getEmeraldCount();
		final float designMouseX = (mouseX - originX) / scale;
		final float designMouseY = (mouseY - originY) / scale;

		final Matrix3x2fStack pose = guiGraphics.pose();
		pose.pushMatrix();
		pose.translate(originX, originY);
		pose.scale(scale, scale);

		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, WINDOW_TEXTURE, 0, 0, 0, 0, PANEL, PANEL, WINDOW_TEXTURE_SIZE, WINDOW_TEXTURE_SIZE);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, RESIDENT_BAR_TEXTURE, BAR_LEFT, BAR_TOP, 0, 0, BAR_RIGHT - BAR_LEFT, BAR_BOTTOM - BAR_TOP, RESIDENT_BAR_TEXTURE_WIDTH, RESIDENT_BAR_TEXTURE_HEIGHT);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ROUTE_MAP_TEXTURE, MAP_LEFT, BAR_TOP, 0, 0, MAP_RIGHT - MAP_LEFT, BAR_BOTTOM - BAR_TOP, ROUTE_MAP_TEXTURE_WIDTH, ROUTE_MAP_TEXTURE_HEIGHT);

		renderHeader(guiGraphics, emeraldCount);

		for (int i = 0; i < BUTTON_COUNT; ++i) {
			final int x = buttonX(i);
			final int y = buttonY(i);
			final boolean affordable = emeraldCount >= EMERALD_COSTS[i];
			final boolean hovered = designMouseX >= x && designMouseX < x + BUTTON_WIDTH && designMouseY >= y && designMouseY < y + BUTTON_HEIGHT;

			guiGraphics.fill(x, y, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, !affordable ? BUTTON_FILL_UNAVAILABLE : hovered ? BUTTON_FILL_HOVER : BUTTON_FILL);
			drawButtonBorder(guiGraphics, x, y, !affordable ? BUTTON_BORDER_UNAVAILABLE : hovered ? BUTTON_BORDER_HOVER : BUTTON_BORDER);

			final Component amountText = Text.literal("$" + ADD_AMOUNTS[i]);
			guiGraphics.text(font, amountText, x + (BUTTON_WIDTH - font.width(amountText)) / 2, y + (BUTTON_HEIGHT - font.lineHeight) / 2 + 1, affordable ? BUTTON_TEXT : BUTTON_TEXT_UNAVAILABLE);

			final Component costText = Text.literal(String.valueOf(EMERALD_COSTS[i]));
			final int costY = y + BUTTON_HEIGHT + 1;
			final int costWidth = COST_ICON_SIZE + 1 + font.width(costText);
			final int costX = x + (BUTTON_WIDTH - costWidth) / 2;
			guiGraphics.blit(RenderPipelines.GUI_TEXTURED, EMERALD_TEXTURE, costX, costY, 0, 0, COST_ICON_SIZE, COST_ICON_SIZE, EMERALD_TEXTURE_SIZE, EMERALD_TEXTURE_SIZE);
			guiGraphics.text(font, costText, costX + COST_ICON_SIZE + 1, costY - 1, affordable ? COLOR_COST : COLOR_COST_UNAVAILABLE);
		}

		pose.popMatrix();
	}

	private void renderHeader(GuiGraphicsExtractor guiGraphics, int emeraldCount) {
		final Component emeraldText = Text.translatable("gui.mtr.emeralds", emeraldCount);
		final Component balanceText = Text.translatable("gui.mtr.balance", balance);
		final int emeraldX = HEADER_RIGHT - font.width(emeraldText);
		final int balanceX = emeraldX - font.width(balanceText) - HEADER_GAP;

		final String stationName = font.plainSubstrByWidth(TicketMachineHelper.getCurrentStationName(), Math.max(0, balanceX - HEADER_GAP - HEADER_LEFT));
		if (!stationName.isEmpty()) {
			guiGraphics.text(font, Text.literal(stationName), HEADER_LEFT, HEADER_Y, COLOR_HEADER);
		}

		guiGraphics.text(font, emeraldText, emeraldX, HEADER_Y, COLOR_HEADER);
		if (balanceX >= HEADER_LEFT) {
			guiGraphics.text(font, balanceText, balanceX, HEADER_Y, COLOR_HEADER);
		}
	}

	private static void drawButtonBorder(GuiGraphicsExtractor guiGraphics, int x, int y, int color) {
		guiGraphics.fill(x, y, x + BUTTON_WIDTH, y + 1, color);
		guiGraphics.fill(x, y + BUTTON_HEIGHT - 1, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, color);
		guiGraphics.fill(x, y + 1, x + 1, y + BUTTON_HEIGHT - 1, color);
		guiGraphics.fill(x + BUTTON_WIDTH - 1, y + 1, x + BUTTON_WIDTH, y + BUTTON_HEIGHT - 1, color);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		if (super.mouseClicked(event, isDoubleClick) || !UtilitiesClient.isLeftClick(event)) {
			return false;
		}

		updateLayout();
		final float scale = scale();
		final double designMouseX = (event.x() - originX) / scale;
		final double designMouseY = (event.y() - originY) / scale;
		final int emeraldCount = getEmeraldCount();

		for (int i = 0; i < BUTTON_COUNT; ++i) {
			final int x = buttonX(i);
			final int y = buttonY(i);
			if (designMouseX >= x && designMouseX < x + BUTTON_WIDTH && designMouseY >= y && designMouseY < y + BUTTON_HEIGHT && emeraldCount >= EMERALD_COSTS[i]) {
				PacketTrainDataGuiClient.addBalanceC2S(ADD_AMOUNTS[i], EMERALD_COSTS[i]);
				balance += ADD_AMOUNTS[i];
				return true;
			}
		}

		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

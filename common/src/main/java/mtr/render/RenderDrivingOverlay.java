package mtr.render;

import cn.zbx1425.mtrsteamloco.gui.VirtualDriveOverlay;
import mtr.MTRClient;
import mtr.data.*;
import mtr.mappings.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

import java.util.Locale;

/**
 * Manual driving HMI shown while the driver key is held inside a train.
 * <p>
 * It is made up of a console panel (speedometer, traction/brake notch, station
 * and stop-alignment information plus a column of function keys) and a door
 * panel listing the door state of every car of the consist.
 */
public class RenderDrivingOverlay implements IGui {

	private static int accelerationSign;
	private static float doorValue;
	private static float speed;
	private static String thisStation;
	private static String nextStation;
	private static String thisRoute;
	private static int coolDown;

	private static int trainCars;
	private static int cabCar;
	private static boolean[] carDoorLeftOpen = new boolean[0];
	private static boolean[] carDoorRightOpen = new boolean[0];
	private static double stoppingDistance;
	private static boolean onRoute;
	private static boolean hasUpcomingStop;
	private static int speedLimitKph;
	private static boolean automatic;

	private static float displayedSpeed;

	private static final int MARGIN = 6;
	/** The vanilla hotbar owns the bottom centre of the screen, so the panels stay clear of it. */
	private static final int HOTBAR_INSET = 22;
	private static final int CONSOLE_WIDTH = 238;
	private static final int CONSOLE_HEIGHT = 102;
	private static final float GAUGE_RADIUS = 42;
	private static final int BUTTON_WIDTH = 44;
	private static final int BUTTON_HEIGHT = 9;
	private static final int PANEL_GAP = 6;

	private static final int DOOR_CELL = 16;
	private static final int DOOR_CELL_MIN = 8;
	private static final int DOOR_CELL_ABS_MIN = 5;
	private static final int DOOR_PANEL_PADDING = 12;
	private static final int DOOR_HEADER = 17;
	private static final int DOOR_ROW_STRIDE = 50;
	private static final int DOOR_ROW_CONTENT = 44;
	private static final int DOOR_MAX_ROWS = 4;

	private static final int COL_PANEL = 0xE0101418;
	private static final int COL_BORDER = 0xFF39536B;
	private static final int COL_BORDER_DARK = 0xFF1B2836;
	private static final int COL_TEXT = 0xFFE6EFF6;
	private static final int COL_TEXT_DIM = 0xFF93A6B4;
	private static final int COL_TEXT_FAINT = 0xFF63798A;
	private static final int COL_BLUE = 0xFF3FA9F5;
	private static final int COL_GREEN = 0xFF3DE07F;
	private static final int COL_YELLOW = 0xFFFFC53D;
	private static final int COL_RED = 0xFFFF4B45;
	private static final int COL_DIAL_BEZEL = 0xFF243444;
	private static final int COL_DIAL_FACE = 0xFF070C11;
	private static final int COL_TICK = 0xFFC3D2DE;
	private static final int COL_TICK_MINOR = 0xFF5F7183;
	private static final int COL_TICK_RED = 0xFFB04038;
	private static final int COL_CAR_BAR = 0xFF1D5FA8;
	private static final int COL_CAR_CAB = 0xFF4FA9F0;
	private static final int COL_BUTTON_ON = 0xFF1E6FA8;
	private static final int COL_BUTTON_OFF = 0xFF15202B;

	private static final String[] BUTTON_KEYS = {
			"gui.mtr.drive.button_load",
			"gui.mtr.drive.button_mode",
			"gui.mtr.drive.button_door",
			"gui.mtr.drive.button_signal",
			"gui.mtr.drive.button_other",
			"gui.mtr.drive.button_ato",
			"gui.mtr.drive.button_stop",
			"gui.mtr.drive.button_troubleshoot",
			"gui.mtr.drive.button_reset"
	};

	public static void render(GuiGraphicsExtractor guiGraphics) {
		VirtualDriveOverlay.render(guiGraphics, Minecraft.getInstance().getDeltaTracker());

		if (coolDown > 0) {
			coolDown--;
		} else {
			return;
		}

		final Minecraft client = Minecraft.getInstance();
		final LocalPlayer player = client.player;
		if (player == null) {
			return;
		}

		final Font font = client.font;
		// Frame rate independent damping so the needle does not jump between updates.
		final float deltaTicks = MTRClient.getLastFrameDuration();
		displayedSpeed += ((speed * 3.6F) - displayedSpeed) * (float) (1 - Math.exp(-deltaTicks / 2.0));

		final int screenWidth = guiGraphics.guiWidth();
		// Both panels are anchored to the same baseline so they share one row above the hotbar.
		final int bottom = guiGraphics.guiHeight() - HOTBAR_INSET - MARGIN;

		guiGraphics.pose().pushMatrix();
		renderConsole(guiGraphics, font, bottom);
		renderDoorPanel(guiGraphics, font, screenWidth, bottom);
		guiGraphics.pose().popMatrix();
	}

	private static void renderConsole(GuiGraphicsExtractor g, Font font, int bottom) {
		final int left = MARGIN;
		final int top = Math.max(MARGIN, bottom - CONSOLE_HEIGHT);
		final int right = left + CONSOLE_WIDTH;
		final int buttonX = right - BUTTON_WIDTH - 5;

		drawPanel(g, left, top, right, top + CONSOLE_HEIGHT);
		g.fill(buttonX - 3, top + 3, buttonX - 2, top + CONSOLE_HEIGHT - 3, COL_BORDER_DARK);

		final float gaugeX = left + 50;
		final float gaugeY = top + CONSOLE_HEIGHT / 2F;
		renderGauge(g, font, gaugeX, gaugeY, GAUGE_RADIUS);

		final int infoX = left + 98;
		final int infoWidth = buttonX - 10 - infoX;

		// Current notch, drawn large like the traction/brake indicator of a driver display unit.
		final String notchText;
		final int notchColor;
		if (accelerationSign > 0) {
			notchText = "P" + accelerationSign;
			notchColor = COL_BLUE;
		} else if (accelerationSign < 0) {
			notchText = "B" + -accelerationSign;
			notchColor = COL_RED;
		} else {
			notchText = "N";
			notchColor = COL_TEXT_DIM;
		}
		drawScaledText(g, font, notchText, infoX, top + 5, 2.2F, notchColor);

		g.text(font, t(automatic ? "gui.mtr.drive.mode_auto" : "gui.mtr.drive.mode_manual"), infoX + 36, top + 8, automatic ? COL_BLUE : COL_GREEN, false);
		g.text(font, tf("gui.mtr.drive.speed_limit", speedLimitKph), infoX + 36, top + 19, COL_TEXT_DIM, false);

		int y = top + 30;
		g.text(font, fit(font, t("gui.mtr.drive.this_station"), thisStation, infoWidth), infoX, y, COL_TEXT, false);
		y += 11;
		g.text(font, fit(font, t("gui.mtr.drive.next_station"), nextStation, infoWidth), infoX, y, COL_YELLOW, false);
		y += 11;

		final String stopValue;
		final int stopColor;
		if (onRoute && hasUpcomingStop) {
			final double absDistance = Math.abs(stoppingDistance);
			if (absDistance < 0.5) {
				stopValue = t("gui.mtr.drive.stop_exact");
				stopColor = COL_GREEN;
			} else if (absDistance < 5) {
				stopValue = String.format(Locale.ROOT, "%+.2f m", stoppingDistance);
				stopColor = COL_GREEN;
			} else if (absDistance < 20) {
				stopValue = String.format(Locale.ROOT, "%+.1f m", stoppingDistance);
				stopColor = COL_YELLOW;
			} else {
				stopValue = String.format(Locale.ROOT, "%.0f m", stoppingDistance);
				stopColor = COL_TEXT;
			}
		} else if (onRoute) {
			stopValue = t("gui.mtr.drive.stop_running");
			stopColor = COL_TEXT_FAINT;
		} else {
			stopValue = "--";
			stopColor = COL_TEXT_FAINT;
		}
		g.text(font, fit(font, "", tf("gui.mtr.drive.stop_status", stopValue), infoWidth), infoX, y, stopColor, false);
		y += 11;

		g.text(font, fit(font, t("gui.mtr.drive.route"), thisRoute, infoWidth), infoX, y, COL_TEXT_DIM, false);
		y += 11;

		final String doorText;
		final int doorColor;
		if (doorValue <= 0) {
			doorText = t("gui.mtr.drive.door_closed");
			doorColor = COL_TEXT_DIM;
		} else if (doorValue < 1) {
			doorText = t("gui.mtr.drive.door_moving");
			doorColor = COL_YELLOW;
		} else {
			doorText = t("gui.mtr.drive.door_open");
			doorColor = COL_GREEN;
		}
		g.text(font, fit(font, "", tf("gui.mtr.drive.door_status", doorText), infoWidth), infoX, y, doorColor, false);
		y += 11;

		drawScaledText(g, font, fit(font, "", t("gui.mtr.drive.hint"), (int) (infoWidth / 0.75F)), infoX, y, 0.75F, COL_TEXT_FAINT);

		drawButtons(g, font, buttonX, top + 7);
	}

	private static void renderGauge(GuiGraphicsExtractor g, Font font, float cx, float cy, float radius) {
		fillCircle(g, cx, cy, radius + 3, COL_DIAL_BEZEL);
		fillCircle(g, cx, cy, radius, COL_DIAL_FACE);

		final int maxSpeed = gaugeMaxSpeed();
		final int majorStep = gaugeStep(maxSpeed);
		final int majorCount = Math.max(1, maxSpeed / majorStep);
		final int minorCount = majorCount * 5;

		for (int i = 0; i <= minorCount; i++) {
			final boolean major = i % 5 == 0;
			final float fraction = i / (float) minorCount;
			final float value = maxSpeed * fraction;
			final float angle = (float) Math.toRadians(-140 + fraction * 280);
			final float halfWidth = major ? 1.2F : 0.7F;
			final float outer = radius - 4;
			final float inner = major ? radius - 13 : radius - 9;
			final int color = value > speedLimitKph + 0.01F ? COL_TICK_RED : major ? COL_TICK : COL_TICK_MINOR;

			g.pose().pushMatrix();
			g.pose().rotateAbout(angle + (float) Math.PI / 2, cx, cy);
			g.fill((int) (cx - halfWidth), (int) (cy - outer), (int) (cx + halfWidth), (int) (cy - inner), color);
			g.pose().popMatrix();

			if (major) {
				final String label = Integer.toString(Math.round(value));
				final float labelRadius = radius - 18;
				final float px = cx + (float) Math.cos(angle) * labelRadius;
				final float py = cy + (float) Math.sin(angle) * labelRadius;
				g.text(font, label, (int) (px - font.width(label) / 2F), (int) (py - 4), COL_TEXT_DIM, false);
			}
		}

		// Digital read-out
		g.fill((int) cx - 10, (int) cy + 8, (int) cx + 10, (int) cy + 27, 0xCC000000);
		g.outline((int) cx - 10, (int) cy + 8, 20, 19, 0xFF2C4257);
		final String speedText = Integer.toString((int) Math.round(Math.max(displayedSpeed, 0)));
		drawScaledCenteredText(g, font, speedText, cx, (int) cy + 12, speedText.length() >= 3 ? 1 : 1.6F, COL_TEXT);
		drawScaledCenteredText(g, font, t("gui.mtr.drive.unit_kmh"), cx, (int) cy + 28, 0.6F, COL_TEXT_FAINT);

		// Needle
		final float needleFraction = Math.max(0, Math.min(1, displayedSpeed / maxSpeed));
		final float needleAngle = (float) Math.toRadians(-140 + needleFraction * 280);
		g.pose().pushMatrix();
		g.pose().rotateAbout(needleAngle + (float) Math.PI / 2, cx, cy);
		g.fill((int) cx - 1, (int) (cy - radius + 12), (int) cx + 1, (int) cy, COL_RED);
		g.pose().popMatrix();
		fillCircle(g, cx, cy, 3.5F, 0xFFD9E4EC);
		fillCircle(g, cx, cy, 1.5F, 0xFF2C4257);

		// Speed limit marker on the rim
		final float limitFraction = Math.max(0, Math.min(1, speedLimitKph / (float) maxSpeed));
		final float limitAngle = (float) Math.toRadians(-140 + limitFraction * 280);
		g.pose().pushMatrix();
		g.pose().rotateAbout(limitAngle + (float) Math.PI / 2, cx, cy);
		g.fill((int) cx - 2, (int) (cy - radius + 1), (int) cx + 2, (int) (cy - radius + 8), COL_RED);
		g.pose().popMatrix();
	}

	private static void renderDoorPanel(GuiGraphicsExtractor g, Font font, int screenWidth, int bottom) {
		final int cars = trainCars;
		if (cars <= 0 || carDoorLeftOpen.length < cars) {
			return;
		}

		int openCars = 0;
		for (int i = 0; i < cars; i++) {
			if (carDoorLeftOpen[i] || carDoorRightOpen[i]) {
				openCars++;
			}
		}
		final String title = t("gui.mtr.drive.door_panel_title");
		final String summary = tf("gui.mtr.drive.door_open_count", openCars, cars);
		// The header needs room of its own, otherwise the title and the counter collide on short consists.
		final int headerWidth = font.width(title) + 8 + font.width(summary) + DOOR_PANEL_PADDING;

		// The console panel owns the left side of the screen, so the door panel only gets what is
		// left of it. Tighten the cells first and wrap onto extra rows only when that is not enough.
		final int available = screenWidth - MARGIN - CONSOLE_WIDTH - PANEL_GAP - MARGIN;
		final int maxRows = Math.max(1, Math.min(DOOR_MAX_ROWS,
				(bottom - MARGIN - DOOR_HEADER - DOOR_ROW_CONTENT - 5) / DOOR_ROW_STRIDE + 1));
		int cell = DOOR_CELL;
		int rows = 1;
		int perRow = cars;
		int panelWidth;
		while (true) {
			perRow = (cars + rows - 1) / rows;
			panelWidth = Math.max(DOOR_PANEL_PADDING + perRow * cell, headerWidth);
			if (panelWidth <= available) {
				break;
			}
			if (cell > DOOR_CELL_MIN) {
				cell--;
			} else if (rows < maxRows) {
				rows++;
				cell = DOOR_CELL;
			} else {
				break;
			}
		}
		// Last resort, so the panel can never spill off a very narrow screen.
		while (cell > DOOR_CELL_ABS_MIN && Math.max(DOOR_PANEL_PADDING + perRow * cell, headerWidth) > available) {
			cell--;
		}
		panelWidth = Math.max(DOOR_PANEL_PADDING + perRow * cell, headerWidth);

		final float textScale = cell >= 14 ? 1 : cell >= 11 ? 0.85F : 0.7F;
		final int panelHeight = DOOR_HEADER + (rows - 1) * DOOR_ROW_STRIDE + DOOR_ROW_CONTENT + 5;
		final int left = Math.max(MARGIN, screenWidth - panelWidth - MARGIN);
		final int top = bottom - panelHeight;
		final int right = left + panelWidth;

		drawPanel(g, left, top, right, top + panelHeight);

		g.text(font, title, left + 6, top + 5, COL_TEXT, false);
		g.text(font, summary, right - 6 - font.width(summary), top + 5, openCars > 0 ? COL_GREEN : COL_TEXT_FAINT, false);

		for (int row = 0; row < rows; row++) {
			final int firstCar = row * perRow;
			final int carsInRow = Math.min(perRow, cars - firstCar);
			if (carsInRow <= 0) {
				break;
			}
			final int rowTop = top + DOOR_HEADER + row * DOOR_ROW_STRIDE;
			final int rowBottom = rowTop + 16;
			// Centre the row inside the panel, which may be wider than the cells alone need.
			final int rowLeft = left + (panelWidth - carsInRow * cell) / 2;

			g.fill(rowLeft, rowTop, rowLeft + carsInRow * cell, rowBottom, COL_CAR_BAR);

			for (int i = firstCar; i < firstCar + carsInRow; i++) {
				final int column = i - firstCar;
				final int x = rowLeft + column * cell;
				final float centerX = x + (cell - 1) / 2F;
				final boolean leftOpen = carDoorLeftOpen[i];
				final boolean rightOpen = carDoorRightOpen[i];
				final boolean open = leftOpen || rightOpen;
				final boolean isCab = i == cabCar;
				final String carLabel = Integer.toString(i + 1);

				if (isCab) {
					g.fill(x, rowTop, x + cell - 1, rowBottom, COL_CAR_CAB);
				}
				if (column > 0) {
					g.fill(x - 1, rowTop, x, rowBottom, 0x55305070);
				}
				drawScaledCenteredText(g, font, carLabel, centerX, rowTop + 5, Math.min(textScale, (cell - 1) / (6F * carLabel.length())), isCab ? ARGB_WHITE : 0xFFEAF2FA);
				drawScaledCenteredText(g, font, open ? "1" : "0", centerX, rowTop + 20, Math.min(textScale * 1.5F, (cell - 1) / 6F), open ? COL_GREEN : COL_TEXT_FAINT);

				final String direction = leftOpen && rightOpen ? t("gui.mtr.drive.door_side_both")
						: leftOpen ? t("gui.mtr.drive.door_side_left")
						: rightOpen ? t("gui.mtr.drive.door_side_right")
						: t("gui.mtr.drive.door_side_none");
				drawScaledCenteredText(g, font, direction, centerX, rowTop + 34, Math.min(textScale * 0.8F, (cell - 1) / 18F), open ? COL_GREEN : COL_TEXT_FAINT);
			}
		}
	}

	private static void drawButtons(GuiGraphicsExtractor g, Font font, int x, int top) {
		final boolean[] active = {
				accelerationSign > 0,   // load / traction
				automatic,              // mode
				doorValue > 0,          // door control
				onRoute,                // signal
				false,                  // other
				automatic,              // ATO
				speed <= 0.01F,         // stop end
				false,                  // troubleshooting
				false                   // reset
		};

		for (int i = 0; i < BUTTON_KEYS.length; i++) {
			final int buttonTop = top + i * (BUTTON_HEIGHT + 1);
			final boolean on = active[i];
			g.fill(x, buttonTop, x + BUTTON_WIDTH, buttonTop + BUTTON_HEIGHT, on ? COL_BUTTON_ON : COL_BUTTON_OFF);
			g.outline(x, buttonTop, BUTTON_WIDTH, BUTTON_HEIGHT, on ? COL_BLUE : COL_BORDER_DARK);
			drawScaledText(g, font, t(BUTTON_KEYS[i]), x + 5, buttonTop + 1, 0.8F, on ? ARGB_WHITE : COL_TEXT_FAINT);
		}
	}

	private static void drawPanel(GuiGraphicsExtractor g, int left, int top, int right, int bottom) {
		g.fill(left, top, right, bottom, COL_PANEL);
		g.outline(left, top, right - left, bottom - top, COL_BORDER);
		g.fill(left + 1, top + 1, right - 1, top + 3, COL_BORDER_DARK);
	}

	private static void fillCircle(GuiGraphicsExtractor g, float cx, float cy, float radius, int color) {
		final int r = (int) Math.ceil(radius);
		for (int dy = -r; dy <= r; dy++) {
			final float half = (float) Math.sqrt(Math.max(0, radius * radius - dy * dy));
			if (half < 0.5F) {
				continue;
			}
			g.fill((int) (cx - half), (int) (cy + dy), (int) Math.ceil(cx + half), (int) (cy + dy + 1), color);
		}
	}

	private static int gaugeMaxSpeed() {
		final float target = Math.max(Math.max(speedLimitKph, speed * 3.6F), 20) * 1.1F;
		for (final int candidate : new int[]{40, 60, 80, 100, 120, 160, 200, 250, 300, 350, 400, 450}) {
			if (target <= candidate) {
				return candidate;
			}
		}
		return (int) (Math.ceil(target / 50F) * 50);
	}

	private static int gaugeStep(int maxSpeed) {
		final int[] steps = {5, 10, 20, 25, 50, 100, 150};
		for (final int maxDivisions : new int[]{6, 8}) {
			for (final int step : steps) {
				if (maxSpeed % step == 0 && maxSpeed / step <= maxDivisions) {
					return step;
				}
			}
		}
		return Math.max(1, maxSpeed / 8);
	}

	private static void drawScaledText(GuiGraphicsExtractor g, Font font, String text, int x, int y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		g.text(font, text, 0, 0, color, false);
		g.pose().popMatrix();
	}

	private static void drawScaledCenteredText(GuiGraphicsExtractor g, Font font, String text, float centerX, int y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(centerX, y);
		g.pose().scale(scale, scale);
		g.centeredText(font, text, 0, 0, color);
		g.pose().popMatrix();
	}

	private static String t(String key) {
		return Text.translatable(key).getString();
	}

	private static String tf(String key, Object... args) {
		return Text.translatable(key, args).getString();
	}

	private static String fit(Font font, String prefix, String value, int maxWidth) {
		final String text = value == null ? "--" : value;
		if (font.width(prefix + text) <= maxWidth) {
			return prefix + text;
		}
		String shortened = text;
		while (shortened.length() > 1 && font.width(prefix + shortened + "...") > maxWidth) {
			shortened = shortened.substring(0, shortened.length() - 1);
		}
		return prefix + shortened + "...";
	}

	public static void setData(int accelerationSign, TrainClient trainClient) {
		RenderDrivingOverlay.accelerationSign = accelerationSign;
		RenderDrivingOverlay.doorValue = trainClient.getDoorValue();
		coolDown = 2;
		RenderDrivingOverlay.speed = trainClient.getSpeed() * 20;
		final Route thisRoute = trainClient.getThisRoute();
		final Route nextRoute = trainClient.getNextRoute();
		final Station thisStation = trainClient.getThisStation();
		final Station nextStation = trainClient.getNextStation();
		RenderDrivingOverlay.thisStation = thisStation == null ? null : IGui.formatStationName(thisStation.name);
		RenderDrivingOverlay.nextStation = nextStation == null ? nextRoute == null ? null : IGui.formatStationName(nextRoute.name) : IGui.formatStationName(nextStation.name);
		RenderDrivingOverlay.thisRoute = thisRoute == null ? null : IGui.formatStationName(thisRoute.name);

		trainCars = trainClient.trainCars;
		cabCar = trainClient.isReversed() ? trainCars - 1 : 0;
		if (carDoorLeftOpen.length != trainCars) {
			carDoorLeftOpen = new boolean[Math.max(trainCars, 0)];
			carDoorRightOpen = new boolean[Math.max(trainCars, 0)];
		}
		for (int i = 0; i < trainCars && i < carDoorLeftOpen.length; i++) {
			carDoorLeftOpen[i] = trainClient.isCarDoorLeftOpen(i);
			carDoorRightOpen[i] = trainClient.isCarDoorRightOpen(i);
		}

		onRoute = trainClient.isOnRoute();
		stoppingDistance = trainClient.getStoppingDistance();
		hasUpcomingStop = trainClient.hasUpcomingStop();
		final RailType speedLimit = Train.convertMaxManualSpeed(trainClient.maxManualSpeed);
		speedLimitKph = speedLimit == null ? RailType.IRON.speedLimit : speedLimit.speedLimit;
		automatic = !trainClient.isCurrentlyManual();
	}
}

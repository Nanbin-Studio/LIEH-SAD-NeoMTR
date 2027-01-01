package com.Nanbin.client.Screen;

import com.Nanbin.client.JavaScriptSupport.CRTJsSignLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * 全局 JS 样式选择器：列出所有可用脚本，选中后回调 {@code onSelect(scriptId)}；
 * 选择「无样式」时回调 {@code onSelect(null)}。
 *
 * <p>移植自上游 {@code com.Nanbin.client.Screen.JSSignSelectorScreen}（1.20.1+mtr3）。
 * 上游依赖 {@code NanbinUIScreen} 的标题/图标/滚动条体系，26.3 移植没有该体系，
 * 因此用原生 {@code Screen} + 按钮列表实现同样的「标题 → 脚本列表 → 无样式 / 取消」结构，
 * 脚本来源改为当前移植的 {@link CRTJsSignLoader#ids()}（读取同一份 crt_js_signs_config.json）。</p>
 */
public class JSSignSelectorScreen extends Screen {

	private static final int BUTTON_WIDTH = 200;
	private static final int BUTTON_HEIGHT = 20;
	private static final int VISIBLE_ROWS = 8;

	private final Screen parent;
	private final String currentScriptId;
	private final Consumer<String> onSelect;
	private final List<String> scriptIds = new ArrayList<>();
	private int scroll;

	public JSSignSelectorScreen(Screen parent, String currentScriptId, Consumer<String> onSelect) {
		super(Component.translatable("gui.nanbin.js_style.title"));
		this.parent = parent;
		this.currentScriptId = currentScriptId;
		this.onSelect = onSelect;
		scriptIds.addAll(CRTJsSignLoader.ids());
		Collections.sort(scriptIds);
	}

	/** 脚本显示名称（与上游 JSSignConfig#getDisplayNameKey 的默认键一致）。 */
	public static Component getScriptName(String scriptId) {
		final String key = "js_sign.nanbin." + scriptId;
		final Component name = Component.translatable(key);
		return key.equals(name.getString()) ? Component.literal(scriptId) : name;
	}

	@Override
	protected void init() {
		final int centerX = width / 2;
		final int top = 40;
		for (int row = 0; row < VISIBLE_ROWS; row++) {
			final int index = scroll + row;
			if (index >= scriptIds.size()) {
				break;
			}
			final String scriptId = scriptIds.get(index);
			final Button button = Button.builder(getScriptName(scriptId), ignored -> selectScript(scriptId))
					.bounds(centerX - BUTTON_WIDTH / 2, top + row * (BUTTON_HEIGHT + 2), BUTTON_WIDTH, BUTTON_HEIGHT).build();
			button.active = !scriptId.equals(currentScriptId);
			addRenderableWidget(button);
		}
		final int listBottom = top + VISIBLE_ROWS * (BUTTON_HEIGHT + 2);
		final Button up = Button.builder(Component.literal("▲"), ignored -> {
			if (scroll > 0) {
				scroll--;
				rebuildWidgets();
			}
		}).bounds(centerX - BUTTON_WIDTH / 2 - 22, listBottom, 20, BUTTON_HEIGHT).build();
		up.active = scroll > 0;
		addRenderableWidget(up);
		final Button down = Button.builder(Component.literal("▼"), ignored -> {
			if (scroll + VISIBLE_ROWS < scriptIds.size()) {
				scroll++;
				rebuildWidgets();
			}
		}).bounds(centerX + BUTTON_WIDTH / 2 + 2, listBottom, 20, BUTTON_HEIGHT).build();
		down.active = scroll + VISIBLE_ROWS < scriptIds.size();
		addRenderableWidget(down);
		addRenderableWidget(Button.builder(Component.translatable("gui.nanbin.js_style.none"), ignored -> selectScript(null))
				.bounds(centerX - BUTTON_WIDTH / 2, listBottom + 24, BUTTON_WIDTH, BUTTON_HEIGHT).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.nanbin.cancel"), ignored -> onClose())
				.bounds(centerX - BUTTON_WIDTH / 2, listBottom + 46, BUTTON_WIDTH, BUTTON_HEIGHT).build());
	}

	private void selectScript(String scriptId) {
		if (onSelect != null) {
			onSelect.accept(scriptId);
		}
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
		guiGraphics.centeredText(font, Component.translatable("gui.nanbin.js_style.select"), width / 2, 28, 0xFF80DEEA);
	}

	@Override
	public void onClose() {
		if (parent != null) {
			minecraft.setScreenAndShow(parent);
		} else {
			super.onClose();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

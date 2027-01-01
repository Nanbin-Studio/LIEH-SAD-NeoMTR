package com.Nanbin.client.Screen;

import com.Nanbin.client.JavaScriptSupport.CustomTextCodec;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Set;

/**
 * 自定义文本屏幕：把文本写入 selectedIds 供 JS 样式读取，也可在普通指示牌编辑器
 * 选中 {@code nanbin_custom_text} 系列标志时打开。
 *
 * <p>移植自上游 {@code com.Nanbin.client.Screen.CustomTextScreen}（1.20.1+mtr3），
 * 用 26.3 的 {@code GuiGraphicsExtractor}/{@code EditBox}/{@code setScreenAndShow} 重写，
 * 布局常量（字段 200×20、最大 64 字、按钮 180×20、标题 y=15）与上游一致。</p>
 */
public class CustomTextScreen extends Screen {

	private static final int FIELD_WIDTH = 200;
	private static final int FIELD_HEIGHT = 20;
	private static final int FIELD_MAX_LENGTH = 64;
	private static final int ARGB_WHITE = 0xFFFFFFFF;

	private final Screen parent;
	private final Set<Long> selectedIds;
	private final Runnable onSave;
	private final EditBox textField;

	public CustomTextScreen(Screen parent, Set<Long> selectedIds, Runnable onSave) {
		super(Component.translatable("gui.nanbin.custom_text.title"));
		this.parent = parent;
		this.selectedIds = selectedIds;
		this.onSave = onSave;
		textField = new EditBox(net.minecraft.client.Minecraft.getInstance().font, 0, 0, FIELD_WIDTH, FIELD_HEIGHT,
				Component.translatable("gui.nanbin.custom_text.title"));
		textField.setMaxLength(FIELD_MAX_LENGTH);
	}

	@Override
	protected void init() {
		super.init();
		final int centerX = width / 2;
		textField.setPosition(centerX - FIELD_WIDTH / 2, 40);
		textField.setValue(CustomTextCodec.readCustomText(selectedIds));
		addRenderableWidget(textField);
		addRenderableWidget(Button.builder(Component.translatable("gui.nanbin.save"), button -> save())
				.bounds(centerX - 90, 70, 180, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
				.bounds(centerX - 90, 98, 180, 20).build());
	}

	private void save() {
		CustomTextCodec.writeCustomText(selectedIds, textField.getValue());
		if (onSave != null) {
			onSave.run();
		}
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.centeredText(font, title, width / 2, 15, ARGB_WHITE);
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

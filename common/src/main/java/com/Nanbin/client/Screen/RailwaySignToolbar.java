package com.Nanbin.client.Screen;

import com.Nanbin.InterfaceClass.CRTSignLayout;
import com.Nanbin.Registry.RegBlock.BlockCRTRailwaySign;
import com.Nanbin.client.ClientData.SignClipboard;
import com.Nanbin.client.JavaScriptSupport.CRTJsSignLoader;
import com.Nanbin.packet.LayoutPacket;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import mtr.RegistryClient;
import mtr.data.NameColorDataBase;
import mtr.mappings.Text;
import mtr.screen.DashboardListSelectorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 恢复上游 {@code com.Nanbin.mixin.RailwaySignScreenMixin} 对 MTR 告示牌编辑器的增强。
 *
 * <p>上游用 mixin 注入：撤销 / 复制 / 粘贴 / 清空工具按钮、屏幕底部 JS 样式按钮、
 * {@code nanbin_custom_text} 与线路/站名标志的选择器拦截，以及 JS 样式下锁定格子编辑。
 * GPT 移植时把这些全部替换成一个「CRT Layout」按钮，丢失了原有屏幕功能。
 * 26.3 没有上游的 {@code ScreenMapper}/NanbinUI 体系，因此这里用原生 Screen/Button 复刻
 * 同样的按钮位置（右侧 x = width - 35、y = 60 + 30n、30×20；底部 width/4、height-20、
 * width/2×20）与相同的 {@link SignClipboard} 语义；JS 样式改为写入当前移植的布局
 * {@code jsStyle} 字段（{@code LayoutPacket.UPDATE}），语义等价于上游「选中样式后清空所有格子」。</p>
 */
public final class RailwaySignToolbar {

	private RailwaySignToolbar() {
	}

	/** 钩子所需的上文，由 {@code mtr.screen.RailwaySignScreen} 在构造时提供。 */
	public record Context(Screen screen, java.util.function.Consumer<Button> addWidget,
						  BlockPos signPos, int length, String[] signIds, Set<Long> selectedIds,
						  Button[] buttonsEdit, Button[] buttonsSelection, Button buttonClear,
						  List<NameColorDataBase> routesForList, List<NameColorDataBase> stationsForList,
						  Runnable sendUpdate) {
	}

	/** 对应上游 {@code nanbin$addCopyPasteButtons} / {@code nanbin$addToolbarButtons}（在 init 尾部调用）。 */
	public static void attach(Context c, int width, int height) {
		final int x = width - 35;
		final int y = 60;
		final LongAVLTreeSet working = new LongAVLTreeSet(c.selectedIds());
		final boolean locked = isJsStyle(c);

		final Button[] undoHolder = new Button[1];
		undoHolder[0] = Button.builder(Text.translatable("gui.nanbin.undo"), ignored -> {
			SignClipboard.undo(c.signPos(), c.length(), c.signIds(), working);
			writeBack(c, working);
			undoHolder[0].active = SignClipboard.canUndo(c.signPos());
		}).bounds(x, y + 90, 30, 20).build();
		undoHolder[0].active = SignClipboard.canUndo(c.signPos());

		final Button copy = Button.builder(Text.translatable("gui.nanbin.copy"), ignored ->
				SignClipboard.copy(c.length(), c.signIds(), new LongAVLTreeSet(c.selectedIds())))
				.bounds(x, y, 30, 20).build();

		final Button paste = Button.builder(Text.translatable("gui.nanbin.paste"), ignored -> {
			SignClipboard.paste(c.signPos(), c.length(), c.signIds(), working);
			writeBack(c, working);
			undoHolder[0].active = SignClipboard.canUndo(c.signPos());
		}).bounds(x, y + 30, 30, 20).build();
		paste.active = SignClipboard.canPaste(c.length());

		final Button clear = Button.builder(Text.translatable("gui.nanbin.clear"), ignored ->
				Minecraft.getInstance().setScreenAndShow(RailwaySignClearConfirmScreen.create(c.screen(), () -> {
					SignClipboard.clear(c.signPos(), c.length(), c.signIds(), working);
					writeBack(c, working);
					undoHolder[0].active = SignClipboard.canUndo(c.signPos());
				}))).bounds(x, y + 60, 30, 20).build();

		c.addWidget().accept(copy);
		c.addWidget().accept(paste);
		c.addWidget().accept(clear);
		c.addWidget().accept(undoHolder[0]);

		// 屏幕底部 JS 样式选择按钮（上游 nanbin$jsStyleButton）：整牌布局样式，仅 CRT 方块可用。
		final String current = currentScriptId(c);
		if (CRTSignEditorScreen.supports(c.signPos())) {
			final Button[] styleHolder = new Button[1];
			styleHolder[0] = Button.builder(current == null ? Text.translatable("gui.nanbin.js_style.select")
					: JSSignSelectorScreen.getScriptName(current), ignored -> {
				final Consumer<String> onSelect = id -> applyJsStyle(c, id);
				Minecraft.getInstance().setScreenAndShow(new JSSignSelectorScreen(c.screen(), current, onSelect));
			}).bounds(width / 4, height - 20, width / 2, 20).build();
			c.addWidget().accept(styleHolder[0]);
		}

		applyLockState(c, locked, copy, paste, clear, undoHolder[0]);
	}

	/** 对应上游 {@code nanbin$applyLockState}：JS 样式下锁定格子编辑与剪贴板工具。 */
	private static void applyLockState(Context c, boolean locked, Button copy, Button paste, Button clear, Button undo) {
		if (locked) {
			for (final Button button : c.buttonsEdit()) {
				button.active = false;
			}
			for (final Button button : c.buttonsSelection()) {
				button.visible = false;
			}
			c.buttonClear().active = false;
		}
		copy.active = !locked;
		paste.active = !locked && SignClipboard.canPaste(c.length());
		clear.active = !locked;
		undo.active = !locked && SignClipboard.canUndo(c.signPos());
	}

	/** 对应上游 {@code nanbin$openRouteNumberSelector} 的自定义文本 / 线路 / 站名拦截。 */
	public static boolean onSetNewSignId(Context c, String signId, int editingIndex) {
		if (isJsStyle(c)) {
			return true;
		}
		if (editingIndex < 0 || editingIndex >= c.signIds().length) {
			return false;
		}
		if ("nanbin_custom_text".equals(signId) || "nanbin_custom_text_flipped".equals(signId)) {
			c.signIds()[editingIndex] = signId;
			Minecraft.getInstance().setScreenAndShow(new CustomTextScreen(c.screen(), c.selectedIds(), c.sendUpdate()));
			return true;
		}
		final boolean isRouteName = "crt_route_name".equals(signId)
				|| "crt_route_name_flipped".equals(signId)
				|| "crt_route_number".equals(signId);
		final boolean isStationName = "crt_station_name".equals(signId);
		if (!isRouteName && !isStationName) {
			return false;
		}
		c.signIds()[editingIndex] = signId;
		final List<NameColorDataBase> list = new ArrayList<>(isStationName ? c.stationsForList() : c.routesForList());
		final Runnable back = () -> Minecraft.getInstance().setScreenAndShow(c.screen());
		Minecraft.getInstance().setScreenAndShow(new DashboardListSelectorScreen(back, list, c.selectedIds(), false, false));
		return true;
	}

	/** 对应上游 {@code nanbin$lockEdit}：JS 样式下不进入格子编辑。 */
	public static boolean onEdit(Context c) {
		return isJsStyle(c);
	}

	/** 对应上游 {@code nanbin$openJSStyleSelector} 的回调：切样式时清空所有格子与选中数据。 */
	private static void applyJsStyle(Context c, String scriptId) {
		String json = "";
		if (scriptId != null) {
			final CRTSignLayout layout = CRTSignLayout.createBlank(Math.max(1, c.signIds().length));
			layout.jsStyleId = scriptId;
			json = layout.toJson();
		}
		if (!LayoutPacket.valid(json)) {
			return;
		}
		final FriendlyByteBuf packet = new FriendlyByteBuf(Unpooled.buffer());
		packet.writeBlockPos(c.signPos());
		packet.writeUtf(json, LayoutPacket.MAX);
		RegistryClient.sendToServer(LayoutPacket.UPDATE, packet);
		for (int i = 0; i < c.signIds().length; i++) {
			c.signIds()[i] = null;
		}
		c.selectedIds().clear();
		c.sendUpdate().run();
	}

	private static void writeBack(Context c, LongAVLTreeSet working) {
		c.selectedIds().clear();
		c.selectedIds().addAll(working);
	}

	/** 当前牌是否启用了整牌 JS 样式（上游以 signIds[0] 的 crt_js_style_ 标记判断，这里读布局 jsStyle）。 */
	private static boolean isJsStyle(Context c) {
		return currentScriptId(c) != null;
	}

	private static String currentScriptId(Context c) {
		if (!CRTSignEditorScreen.supports(c.signPos())) {
			return null;
		}
		final var level = Minecraft.getInstance().level;
		if (level == null || !(level.getBlockEntity(c.signPos()) instanceof BlockCRTRailwaySign.Entity entity)) {
			return null;
		}
		final CRTSignLayout layout = CRTSignLayout.fromJson(entity.layout());
		return layout != null && layout.hasJsStyle() ? layout.jsStyleId : null;
	}

	/** 上游 {@code JSSignConfig.JS_STYLE_PREFIX} 的等价检查（供渲染侧识别旧存档标记）。 */
	public static boolean hasJsStyleMarker(String[] signIds) {
		return signIds != null && signIds.length > 0 && signIds[0] != null && signIds[0].startsWith("crt_js_style_");
	}

	/** 从旧存档的第 0 格标记中取出脚本 id。 */
	public static String styleScriptId(String[] signIds) {
		return hasJsStyleMarker(signIds) ? signIds[0].substring("crt_js_style_".length()) : null;
	}
}

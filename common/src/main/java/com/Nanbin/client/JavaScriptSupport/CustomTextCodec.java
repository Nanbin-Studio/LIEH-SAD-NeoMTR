package com.Nanbin.client.JavaScriptSupport;

import com.Nanbin.Init;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

import java.util.Set;

/**
 * 自定义文本在 {@code selectedIds} 里的编解码，与上游 {@code JSSignEngine.writeCustomText} /
 * {@code readCustomText} 逐位一致：每 3 个 char 打包成一个 long，最高位用
 * {@link #CUSTOM_TEXT_MARKER} 标记，索引放在 48~62 位。
 *
 * <p>上游把这两个方法放在 1262 行的 {@code JSSignEngine}（Nashorn 引擎）里；26.3 移植改用
 * 内置 Rhino + Java2D，不需要整个引擎，因此单独抽出这个类，保证旧存档里的自定义文本仍可读写。</p>
 *
 * <p><b>修复：</b>上游把标记位设在 bit 62，却用 {@code (value >>> 48) & 0x7FFF} 取索引，
 * 标记位右移后正好落在索引的 bit 14，导致写进去的 index=0 被读成 16384，
 * 自定义文本读出来变成一大串 NUL（写/读不自洽）。这里把索引掩码收窄到 0x3FFF（bit 48~61），
 * 与标记位严格分开；容量 16384 块 × 3 字符仍远超界面允许的 64 字。</p>
 */
public final class CustomTextCodec {

	/** 上游 {@code JSSignEngine.CUSTOM_TEXT_MARKER}（bit 62）。 */
	private static final long CUSTOM_TEXT_MARKER = 0x4000000000000000L;
	/** 索引只占 bit 48~61，不侵入标记位。 */
	private static final long INDEX_MASK = 0x3FFFL;
	private static final int MAX_ALLOWED_INDEX = (int) INDEX_MASK;

	private CustomTextCodec() {
	}

	public static void writeCustomText(Set<Long> selectedIds, String text) {
		if (selectedIds == null) {
			return;
		}
		final LongAVLTreeSet working = new LongAVLTreeSet(selectedIds);
		final LongAVLTreeSet filtered = new LongAVLTreeSet();
		for (final long value : working) {
			if ((value & CUSTOM_TEXT_MARKER) != CUSTOM_TEXT_MARKER) {
				filtered.add(value);
			}
		}
		working.clear();
		working.addAll(filtered);
		if (text != null && !text.isEmpty()) {
			final int length = Math.min(text.length(), 3 * (MAX_ALLOWED_INDEX + 1));
			for (int i = 0; i < length; i += 3) {
				final int index = i / 3;
				final long c0 = i < length ? text.charAt(i) : 0;
				final long c1 = i + 1 < length ? text.charAt(i + 1) : 0;
				final long c2 = i + 2 < length ? text.charAt(i + 2) : 0;
				working.add(CUSTOM_TEXT_MARKER | ((long) index << 48) | (c0 << 32) | (c1 << 16) | c2);
			}
		}
		selectedIds.clear();
		selectedIds.addAll(working);
	}

	public static String readCustomText(Set<Long> selectedIds) {
		if (selectedIds == null || selectedIds.isEmpty()) {
			return "";
		}
		final LongAVLTreeSet working = selectedIds instanceof LongAVLTreeSet ? (LongAVLTreeSet) selectedIds : new LongAVLTreeSet(selectedIds);
		int maxIndex = -1;
		for (final long value : working) {
			if ((value & CUSTOM_TEXT_MARKER) == CUSTOM_TEXT_MARKER) {
				final int index = (int) ((value >>> 48) & INDEX_MASK);
				if (index > maxIndex) {
					maxIndex = index;
				}
			}
		}
		if (maxIndex < 0) {
			return "";
		}
		if (maxIndex > MAX_ALLOWED_INDEX) {
			Init.LOGGER.warn("Custom text maxIndex {} exceeds limit {}, returning empty string", maxIndex, MAX_ALLOWED_INDEX);
			return "";
		}
		final char[] chars = new char[(maxIndex + 1) * 3];
		for (final long value : working) {
			if ((value & CUSTOM_TEXT_MARKER) == CUSTOM_TEXT_MARKER) {
				final int index = (int) ((value >>> 48) & INDEX_MASK);
				final int base = index * 3;
				chars[base] = (char) ((value >>> 32) & 0xFFFF);
				chars[base + 1] = (char) ((value >>> 16) & 0xFFFF);
				chars[base + 2] = (char) (value & 0xFFFF);
			}
		}
		int length = chars.length;
		while (length > 0 && chars[length - 1] == 0) {
			length--;
		}
		return new String(chars, 0, length);
	}
}

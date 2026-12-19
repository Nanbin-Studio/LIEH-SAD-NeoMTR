package top.mcmtr.mod.blocks;

import mtr.mappings.Text;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.Collections;
import java.util.List;

public interface MSDTooltipProvider {

	List<Component> getTooltips();

	static Component gold(String key, Object... args) {
		return Text.translatable(key, args).setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD));
	}

	static Component gray(String key, Object... args) {
		return Text.translatable(key, args).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
	}

	static Component red(String key, Object... args) {
		return Text.translatable(key, args).setStyle(Style.EMPTY.withColor(ChatFormatting.RED));
	}

	static List<Component> deprecated() {
		return Collections.singletonList(MSDTooltipProvider.red("tooltip.msd.deprecated"));
	}
}

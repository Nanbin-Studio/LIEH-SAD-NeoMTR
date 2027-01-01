package com.Nanbin.Registry.RegItem;

import mtr.item.ItemBlockEnchanted;
import mtr.mappings.Text;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Upstream item counterpart of the station-colour blocks: {@code mtr.item.ItemBlockEnchanted}
 * (enchantment glint) carrying the upstream {@code tooltip.mtr.station_color} line that used to
 * be appended by {@code BlockStationColor.appendTooltip} /
 * {@code BlockStationColorCeiling.appendTooltip}.
 *
 * <p>On 26.3 item tooltips live on the item, so the tooltip moves here. Rarity (EPIC for the
 * old walls, UNCOMMON for the station-colour ceilings) is applied through
 * {@code Item.Properties.rarity(...)} in {@link Items}.</p>
 */
public class ItemStationEnchantedBlock extends ItemBlockEnchanted {

    public ItemStationEnchantedBlock(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        tooltipAdder.accept(Text.translatable("tooltip.mtr.station_color").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
    }
}

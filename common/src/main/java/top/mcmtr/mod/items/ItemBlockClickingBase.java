package top.mcmtr.mod.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import top.mcmtr.core.data.CatenaryType;
import top.mcmtr.mod.DataComponentTypes;
import top.mcmtr.mod.blocks.BlockNodeBase;

import java.util.function.Consumer;

public abstract class ItemBlockClickingBase extends Item {

	protected final boolean isConnector;
	protected final CatenaryType catenaryType;

	public ItemBlockClickingBase(Properties properties, boolean isConnector, CatenaryType catenaryType) {
		super(properties);
		this.isConnector = isConnector;
		this.catenaryType = catenaryType;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!context.getLevel().isClientSide()) {
			if (clickCondition(context)) {
				final BlockPos posEnd = context.getItemInHand().get(DataComponentTypes.SELECTED_POS.get());
				if (posEnd != null) {
					onEndClick(context, posEnd);
					context.getItemInHand().remove(DataComponentTypes.SELECTED_POS.get());
				} else {
					context.getItemInHand().set(DataComponentTypes.SELECTED_POS.get(), context.getClickedPos());
				}
				return InteractionResult.SUCCESS_SERVER;
			} else {
				return InteractionResult.FAIL;
			}
		} else {
			return super.useOn(context);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
		final BlockPos pos = stack.get(DataComponentTypes.SELECTED_POS.get());
		if (pos != null) {
			tooltipAdder.accept(mtr.mappings.Text.translatable("tooltip.mtr.selected_block", pos.toShortString()).setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)));
		}
	}

	protected void onEndClick(UseOnContext context, BlockPos posEnd) {
		final Level world = context.getLevel();
		final BlockPos posStart = context.getClickedPos();
		final BlockState stateStart = world.getBlockState(posStart);
		final BlockState stateEnd = world.getBlockState(posEnd);
		final Player player = context.getPlayer();
		final ServerPlayer serverPlayer = player instanceof ServerPlayer ? (ServerPlayer) player : null;

		if (stateEnd.getBlock() instanceof BlockNodeBase) {
			if (isConnector) {
				if (!posStart.equals(posEnd)) {
					onConnect(world, context.getItemInHand(), stateStart, stateEnd, posStart, posEnd, serverPlayer);
				}
			} else {
				onRemove(world, posStart, posEnd, serverPlayer);
			}
		}
	}

	protected abstract void onConnect(Level world, ItemStack stack, BlockState stateStart, BlockState stateEnd, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player);

	protected abstract void onRemove(Level world, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player);

	protected boolean clickCondition(UseOnContext context) {
		return context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof BlockNodeBase;
	}
}

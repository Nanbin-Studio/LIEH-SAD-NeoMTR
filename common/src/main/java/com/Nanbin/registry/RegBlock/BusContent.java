package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Registry.NanbinRegistry;
import io.netty.buffer.Unpooled;
import mtr.BrandNewEpicRegistryObject;
import mtr.Items;
import mtr.Registry;
import mtr.RegistryObject;
import mtr.block.BlockTicketProcessor;
import mtr.data.TicketSystem;
import mtr.mappings.BlockEntityMapper;
import mtr.mappings.EntityBlockMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.scores.ScoreAccess;

import java.util.UUID;

public final class BusContent {
    private static final String ID = "bus_ticket_processor";
    public static final Identifier OPEN = Init.id("open_bus_ticket_processor");
    public static final Identifier UPDATE = Init.id("update_bus_ticket_processor");
    private static final BrandNewEpicRegistryObject<Block> BLOCK = new BrandNewEpicRegistryObject<>(
            key -> new Processor(BlockBehaviour.Properties.of().setId(key)));
    private static final RegistryObject<BlockEntityType<Fare>> TYPE = new RegistryObject<>(
            () -> Registry.getBlockEntityType(Fare::new, BLOCK.get()));

    private BusContent() {}

    public static void register() {
        NanbinRegistry.registerBlock(ID, BLOCK);
        NanbinRegistry.registerBlockItem(ID, BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockEntityType(ID, TYPE);
        Registry.registerNetworkPacket(OPEN);
        Registry.registerNetworkReceiver(UPDATE, (server, player, buf) -> {
            // The loader releases the buffer on return. Copy the fields before scheduling.
            if (buf.readableBytes() != 24) return;
            BlockPos pos = buf.readBlockPos();
            long token = buf.readLong();
            int mode = buf.readInt();
            int amount = buf.readInt();
            if (mode < 0 || mode > 1 || amount < 1 || amount > 999999) return;
            server.execute(() -> {
                if (!canEdit(player, pos)) return;
                if (player.level().getBlockEntity(pos) instanceof Fare fare && player.getUUID().equals(fare.editor)
                        && fare.token == token && player.level().getGameTime() <= fare.expires) {
                    fare.editor = null;
                    fare.mode = mode;
                    fare.amount = amount;
                    fare.setChanged();
                }
            });
        });
    }

    private static boolean canEdit(ServerPlayer player, BlockPos pos) {
        return player.isAlive() && !player.isSpectator() && player.mayBuild() && player.isHolding(Items.BRUSH.get())
                && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64
                && player.mayInteract(player.level(), pos);
    }

    private static final class Processor extends BlockTicketProcessor implements EntityBlockMapper {
        public Processor(Properties properties) { super(properties, false, false, false); }

        @Override public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
            return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new Fare(pos, state) : null;
        }

        @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) return InteractionResult.SUCCESS;
            BlockPos base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
            if (!(level.getBlockEntity(base) instanceof Fare fare)) return InteractionResult.FAIL;
            if (player.isHolding(Items.BRUSH.get())) {
                if (!canEdit(serverPlayer, base)) return InteractionResult.FAIL;
                fare.editor = player.getUUID();
                fare.token = UUID.randomUUID().getLeastSignificantBits();
                fare.expires = level.getGameTime() + 2400;
                FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                buf.writeBlockPos(base);
                buf.writeLong(fare.token);
                buf.writeInt(fare.mode);
                buf.writeInt(fare.amount);
                Registry.sendToPlayer(serverPlayer, OPEN, buf);
            } else if (fare.mode == 0) {
                TicketSystem.passThrough(level, base, player, true, true, Init.TICKET, Init.TICKET,
                        Init.TICKET, Init.TICKET, Init.TICKET_ERROR, true);
            } else {
                ScoreAccess score = TicketSystem.getPlayerScore(level, player, TicketSystem.BALANCE_OBJECTIVE);
                boolean paid = score.get() >= fare.amount;
                if (paid) score.add(-fare.amount);
                level.playSound(null, base, paid ? Init.TICKET : Init.TICKET_ERROR, SoundSource.BLOCKS, 1, 1);
                player.sendOverlayMessage(paid ? Component.translatable("gui.mtr.balance", score.get())
                        : Component.translatable("gui.nanbin.ticket_processer.insufficient_balance"));
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static final class Fare extends BlockEntityMapper {
        public int mode;
        public int amount = 5;
        // Edit authorization belongs to this particular placed block and is never saved.
        public UUID editor;
        public long token;
        public long expires;

        public Fare(BlockPos pos, BlockState state) { super(TYPE.get(), pos, state); }

        @Override public void readCompoundTag(ValueInput input) {
            mode = input.getIntOr("mode", 0) == 1 ? 1 : 0;
            amount = Math.clamp(input.getIntOr("amount", 5), 1, 999999);
        }

        @Override public void writeCompoundTag(ValueOutput output) {
            output.putInt("mode", mode);
            output.putInt("amount", amount);
        }
    }
}

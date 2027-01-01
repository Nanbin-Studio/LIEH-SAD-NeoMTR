package cn.zbx1425.mtrsteamloco.item;

import cn.zbx1425.mtrsteamloco.Main;
import cn.zbx1425.mtrsteamloco.data.RailExtraSupplier;
import cn.zbx1425.mtrsteamloco.data.RailModelProperties;
import cn.zbx1425.mtrsteamloco.data.RailModelRegistry;
import cn.zbx1425.mtrsteamloco.network.PacketScreen;
import cn.zbx1425.sowcer.math.Matrix4f;
import cn.zbx1425.sowcer.math.Vector3f;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import mtr.block.BlockNode;
import mtr.data.Rail;
import mtr.data.RailAngle;
import mtr.data.RailType;
import mtr.data.RailwayData;
import mtr.data.TransportMode;
import mtr.item.ItemNodeModifierBase;
import mtr.mappings.Text;
import mtr.packet.PacketTrainDataGuiServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class CompoundCreator extends ItemNodeModifierBase {

    public static final String TAG_TASKS = "tasks";

    public CompoundCreator(Item.Properties properties) {
        super(properties, true, false, false, true);
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        if (!world.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PacketScreen.sendScreenS2C(serverPlayer, "compound_creator");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (clickCondition(ctx)) {
            // Let the base class handle the start/end click of the connection. It reports PASS on
            // the client, which would make the client additionally fire use() and open the task
            // editor on top of the connection flow, so report a consuming result here.
            final InteractionResult result = super.useOn(ctx);
            return result.consumesAction() ? result : InteractionResult.SUCCESS;
        } else {
            // Not a connectable node: open the task editor instead of connecting.
            final Player player = ctx.getPlayer();
            if (player instanceof ServerPlayer serverPlayer) {
                PacketScreen.sendScreenS2C(serverPlayer, "compound_creator");
            }
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    protected void onRemove(Level world, BlockPos start, BlockPos end, Player player, RailwayData data) {
    }

    @Override
    protected void onConnect(Level world, ItemStack stack, TransportMode transportMode, BlockState stateStart, BlockState stateEnd, BlockPos posStart, BlockPos posEnd, RailAngle facingStart, RailAngle facingEnd, Player player, RailwayData railwayData) {
        BlockPos tempPos = posStart;
        posStart = posEnd;
        posEnd = tempPos;
        RailAngle tempFacing = facingStart;
        facingStart = facingEnd;
        facingEnd = tempFacing;
        BlockState tempState = stateStart;
        stateStart = stateEnd;
        stateEnd = tempState;

        if (player == null) return;
        final CompoundTag tag = stack.getOrDefault(Main.TOOL_TAG.get(), new CompoundTag());
        if (tag.contains(TAG_TASKS)) {
            final mtr.data.RailwayDataRailActionsModule acc = railwayData.railwayDataRailActionsModule;
            final List<Task> tasks = new ArrayList<>();
            final CompoundTag tasksTag = tag.getCompoundOrEmpty(TAG_TASKS);
            for (String key : tasksTag.keySet()) {
                final CompoundTag taskTag = tasksTag.getCompoundOrEmpty(key);
                final String type = taskTag.getStringOr(Task.TAG_TYPE, "");
                if (type.equals(SliceTask.TYPE)) {
                    tasks.add(new SliceTask(taskTag));
                } else if (type.equals(RailModifierTask.TYPE)) {
                    tasks.add(new RailModifierTask(taskTag));
                } else if (type.equals(CatenaryTask.TYPE)) {
                    tasks.add(new CatenaryTask(taskTag));
                } else {
                    player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.unknown_task_type", type));
                }
            }
            tasks.sort(Comparator.comparingInt(task -> task.order));
            for (Task task : tasks) {
                if (task instanceof SliceTask sliceTask) {
                    if (railwayData.containsRail(posStart, posEnd)) {
                        acc.getRailActions().add(new SliceAction(acc.getWorld(), player, acc.getRails().get(posStart).get(posEnd), sliceTask));
                    } else {
                        player.sendOverlayMessage(Text.translatable("gui.mtr.rail_not_found_action"));
                    }
                } else if (task instanceof RailModifierTask railModifierTask) {
                    final boolean result = railModifier(world, transportMode, stateStart, stateEnd, posStart, posEnd, facingStart, facingEnd, player, railwayData, railModifierTask.rail, railModifierTask.railType, railModifierTask.isOneWay, railModifierTask.isReversed);
                    Main.LOGGER.info("RailModifierTask result: " + result);
                } else if (task instanceof CatenaryTask catenaryTask) {
                    final Rail rail = railwayData.containsRail(posStart, posEnd) ? acc.getRails().get(posStart).get(posEnd) : null;
                    catenaryTask.execute(world, rail, posStart, posEnd, facingStart, facingEnd, player);
                } else {
                    Main.LOGGER.error("Unknown task type: " + task.name);
                }
            }
            acc.sendUpdateS2C();
        } else {
            player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.no_tasks_found"));
        }
    }

    private static boolean railModifier(Level world, TransportMode transportMode, BlockState stateStart, BlockState stateEnd, BlockPos posStart, BlockPos posEnd, RailAngle facingStart, RailAngle facingEnd, Player player, RailwayData railwayData, Rail baseRail, RailType overrideRailType, boolean isOneWay, boolean isReversed) {
        final RailType railType = overrideRailType == null ? baseRail.railType : overrideRailType;
        if (railType.hasSavedRail && (railwayData.hasSavedRail(posStart) || railwayData.hasSavedRail(posEnd))) {
            if (player != null) {
                player.sendOverlayMessage(Text.translatable("gui.mtr.platform_or_siding_exists"));
            }
            return false;
        }

        final boolean isValidContinuousMovement;
        final RailType newRailType;
        if (transportMode.continuousMovement) {
            final Block blockStart = stateStart.getBlock();
            final Block blockEnd = stateEnd.getBlock();

            if (blockStart instanceof BlockNode.BlockContinuousMovementNode && blockEnd instanceof BlockNode.BlockContinuousMovementNode) {
                if (((BlockNode.BlockContinuousMovementNode) blockStart).isStation && ((BlockNode.BlockContinuousMovementNode) blockEnd).isStation) {
                    isValidContinuousMovement = true;
                    newRailType = railType.hasSavedRail ? railType : RailType.CABLE_CAR_STATION;
                } else {
                    final int differenceX = posEnd.getX() - posStart.getX();
                    final int differenceZ = posEnd.getZ() - posStart.getZ();
                    isValidContinuousMovement = !railType.hasSavedRail && facingStart.isParallel(facingEnd)
                            && ((facingStart.equals(RailAngle.N) || facingStart.equals(RailAngle.S)) && differenceX == 0
                            || (facingStart.equals(RailAngle.E) || facingStart.equals(RailAngle.W)) && differenceZ == 0
                            || (facingStart.equals(RailAngle.NE) || facingStart.equals(RailAngle.SW)) && differenceX == -differenceZ
                            || (facingStart.equals(RailAngle.SE) || facingStart.equals(RailAngle.NW)) && differenceX == differenceZ);
                    newRailType = RailType.CABLE_CAR;
                }
            } else {
                isValidContinuousMovement = false;
                newRailType = railType;
            }
        } else {
            isValidContinuousMovement = true;
            newRailType = railType;
        }

        final RailType p1, p2;
        if (isReversed) {
            p2 = newRailType;
            p1 = isOneWay ? RailType.NONE : newRailType;
        } else {
            p1 = newRailType;
            p2 = isOneWay ? RailType.NONE : newRailType;
        }
        final Rail rail1 = new Rail(posStart, facingStart, posEnd, facingEnd, p1, transportMode);
        final Rail rail2 = new Rail(posEnd, facingEnd, posStart, facingStart, p2, transportMode);

        final boolean goodRadius = rail1.goodRadius() && rail2.goodRadius();
        final boolean isValid = rail1.isValid() && rail2.isValid();

        if (goodRadius && isValid && isValidContinuousMovement) {
            final RailExtraSupplier rail1Extra = (RailExtraSupplier) (Object) rail1;
            final RailExtraSupplier rail2Extra = (RailExtraSupplier) (Object) rail2;
            rail1Extra.partialCopyFrom(baseRail);
            rail2Extra.partialCopyFrom(baseRail);
            rail1Extra.setRenderReversed(!isReversed);
            rail2Extra.setRenderReversed(isReversed);

            railwayData.addRail(player, transportMode, posStart, posEnd, rail1, false);
            final long newId = railwayData.addRail(player, transportMode, posEnd, posStart, rail2, true);
            world.setBlockAndUpdate(posStart, stateStart.setValue(BlockNode.IS_CONNECTED, true));
            world.setBlockAndUpdate(posEnd, stateEnd.setValue(BlockNode.IS_CONNECTED, true));
            PacketTrainDataGuiServer.createRailS2C(world, transportMode, posStart, posEnd, rail1, rail2, newId);
            return true;
        } else if (player != null) {
            player.sendOverlayMessage(Text.translatable(isValidContinuousMovement ? goodRadius ? "gui.mtr.invalid_orientation" : "gui.mtr.radius_too_small" : "gui.mtr.cable_car_invalid_orientation"));
        }
        return false;
    }

    public static class Task {
        public static final String TAG_TYPE = "type";
        public static final String TAG_ORDER = "order";
        public static final String TAG_NAME = "name";

        public int order;
        public String name;

        public Task(int order, String name) {
            this.order = order;
            this.name = name;
        }

        public Task(CompoundTag compoundTag) {
            order = compoundTag.getIntOr(TAG_ORDER, 0);
            name = compoundTag.getStringOr(TAG_NAME, "");
        }

        public Task(Task other) {
            order = other.order;
            name = other.name;
        }

        public void copyFrom(Task other) {
            order = other.order;
            name = other.name;
        }

        public CompoundTag toCompoundTag() {
            final CompoundTag compoundTag = new CompoundTag();
            compoundTag.putInt(TAG_ORDER, order);
            compoundTag.putString(TAG_NAME, name);
            return compoundTag;
        }
    }

    public static class SliceTask extends Task {
        public static final String TYPE = "Slice";

        public int width;
        public int height;
        public double start;
        public Double length;
        public Double interval;
        public double increment;
        public List<Lump> lumps;
        public boolean useYaw;
        public boolean usePitch;
        public boolean useRoll;

        public static final String TAG_HEIGHT = "height";
        public static final String TAG_LENGTH = "length";
        public static final String TAG_START = "start";
        public static final String TAG_WIDTH = "width";
        public static final String TAG_INTERVAL = "interval";
        public static final String TAG_INCREMENT = "increment";
        public static final String TAG_LUMPS = "lumps";
        public static final String TAG_USE_YAW = "use_yaw";
        public static final String TAG_USE_PITCH = "use_pitch";
        public static final String TAG_USE_ROLL = "use_roll";

        public SliceTask() {
            super(0, TYPE);
            this.width = 11;
            this.height = 11;
            this.start = 0;
            this.length = null;
            this.interval = null;
            this.increment = 0.1;
            this.lumps = new ArrayList<>();
            for (int i = 0; i < this.width * this.height; i++) {
                lumps.add(new Lump(null, true));
            }
            this.useYaw = true;
            this.usePitch = true;
            this.useRoll = true;
        }

        public SliceTask(SliceTask other) {
            super(other.order, other.name);
            this.width = other.width;
            this.height = other.height;
            this.start = other.start;
            this.length = other.length;
            this.interval = other.interval;
            this.increment = other.increment;
            this.lumps = Lump.copyFrom(other.lumps);
            this.useYaw = other.useYaw;
            this.usePitch = other.usePitch;
            this.useRoll = other.useRoll;
        }

        public SliceTask(int order, String name, int width, int height, double start, Double length, Double interval, double increment, List<Lump> lumps, boolean useYaw, boolean usePitch, boolean useRoll) {
            super(order, name);
            this.width = width;
            this.height = height;
            this.start = start;
            this.length = length;
            this.interval = interval;
            this.increment = increment;
            this.lumps = lumps;
            this.useYaw = useYaw;
            this.usePitch = usePitch;
            this.useRoll = useRoll;
        }

        public SliceTask(CompoundTag compoundTag) {
            super(compoundTag);
            this.width = compoundTag.getIntOr(TAG_WIDTH, 1);
            this.height = compoundTag.getIntOr(TAG_HEIGHT, 1);
            this.start = compoundTag.getDoubleOr(TAG_START, 0);
            this.length = compoundTag.contains(TAG_LENGTH) ? compoundTag.getDoubleOr(TAG_LENGTH, 0) : null;
            this.interval = compoundTag.contains(TAG_INTERVAL) ? compoundTag.getDoubleOr(TAG_INTERVAL, 0) : null;
            this.increment = compoundTag.getDoubleOr(TAG_INCREMENT, 0.1);
            this.lumps = Lump.fromByteArray(compoundTag.getByteArray(TAG_LUMPS).orElse(new byte[0]));
            if (this.lumps.size() != this.width * this.height) {
                this.lumps = new ArrayList<>();
                for (int i = 0; i < this.width * this.height; i++) {
                    this.lumps.add(new Lump(null, true));
                }
            }
            this.useYaw = compoundTag.getBooleanOr(TAG_USE_YAW, true);
            this.usePitch = compoundTag.getBooleanOr(TAG_USE_PITCH, true);
            this.useRoll = compoundTag.getBooleanOr(TAG_USE_ROLL, false);
        }

        public boolean setWidthAndHeight(int width, int height) {
            if (width < 1 || height < 1) return false;
            if (width % 2 != 1 || height % 2 != 1) return false;
            if (width == this.width && height == this.height) return false;

            final List<Lump> lumps = new ArrayList<>();
            for (int i = 0; i < width * height; i++) lumps.add(new Lump(null, true));
            final int thiMidX = width / 2;
            final int thiMidY = height / 2;
            final int oldMidX = this.width / 2;
            final int oldMidY = this.height / 2;

            for (int i = -thiMidY; i <= thiMidY; i++) {
                final int thiy = thiMidY + i;
                final int oldy = oldMidY + i;
                if (oldy < 0 || oldy >= this.height) continue;
                for (int j = -thiMidX; j <= thiMidX; j++) {
                    final int thix = thiMidX + j;
                    final int oldx = oldMidX + j;
                    if (oldx < 0 || oldx >= this.width) continue;
                    lumps.set(thiy * width + thix, this.lumps.get(oldy * this.width + oldx));
                }
            }
            this.width = width;
            this.height = height;
            this.lumps = lumps;
            return true;
        }

        public void copyFrom(SliceTask other) {
            super.copyFrom(other);
            width = other.width;
            height = other.height;
            start = other.start;
            length = other.length;
            interval = other.interval;
            increment = other.increment;
            lumps = Lump.copyFrom(other.lumps);
            useYaw = other.useYaw;
            usePitch = other.usePitch;
            useRoll = other.useRoll;
        }

        @Override
        public CompoundTag toCompoundTag() {
            final CompoundTag compoundTag = super.toCompoundTag();
            compoundTag.putString(TAG_TYPE, TYPE);
            compoundTag.putInt(TAG_WIDTH, width);
            compoundTag.putInt(TAG_HEIGHT, height);
            compoundTag.putDouble(TAG_START, start);
            if (length != null) {
                compoundTag.putDouble(TAG_LENGTH, length);
            }
            compoundTag.putDouble(TAG_INCREMENT, increment);
            if (interval != null) {
                compoundTag.putDouble(TAG_INTERVAL, interval);
            }
            compoundTag.putByteArray(TAG_LUMPS, Lump.toByteArray(lumps));
            compoundTag.putBoolean(TAG_USE_YAW, useYaw);
            compoundTag.putBoolean(TAG_USE_PITCH, usePitch);
            compoundTag.putBoolean(TAG_USE_ROLL, useRoll);
            return compoundTag;
        }
    }

    public static class Lump {
        public BlockState blockState;
        public boolean replacement;

        public Lump(Lump other) {
            this(other.blockState, other.replacement);
        }

        public Lump(BlockState blockState, boolean replacement) {
            this.blockState = blockState;
            this.replacement = replacement;
        }

        public static byte[] toByteArray(List<Lump> lumps) {
            final ByteArrayOutputStream bos = new ByteArrayOutputStream();
            final DataOutputStream dos = new DataOutputStream(bos);
            try {
                dos.writeInt(lumps.size());
                for (Lump lump : lumps) {
                    final boolean hasState = lump.blockState != null;
                    dos.writeBoolean(hasState);
                    if (hasState) dos.writeInt(Block.getId(lump.blockState));
                    dos.writeBoolean(lump.replacement);
                }
            } catch (IOException e) {
                Main.LOGGER.error("Failed to serialize lumps", e);
            }
            return bos.toByteArray();
        }

        public static List<Lump> fromByteArray(byte[] bytes) {
            final ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
            final DataInputStream dis = new DataInputStream(bis);
            final List<Lump> lumps = new ArrayList<>();
            try {
                final int size = dis.readInt();
                for (int i = 0; i < size; i++) {
                    final boolean hasState = dis.readBoolean();
                    final BlockState blockState = hasState ? Block.stateById(dis.readInt()) : null;
                    lumps.add(new Lump(blockState, dis.readBoolean()));
                }
            } catch (IOException e) {
                Main.LOGGER.error("Failed to deserialize lumps", e);
            }
            return lumps;
        }

        public static List<Lump> copyFrom(List<Lump> lumps) {
            final List<Lump> result = new ArrayList<>(lumps.size());
            for (Lump lump : lumps) {
                result.add(new Lump(lump));
            }
            return result;
        }
    }

    public static class RailModifierTask extends Task {
        public static final String TYPE = "Modifier";

        public Rail rail;
        public RailType railType;
        public boolean isOneWay;
        public boolean isReversed;

        public static final String TAG_RAIL = "rail";
        public static final String TAG_RAIL_TYPE = "rail_type";
        public static final String TAG_IS_ONE_WAY = "is_one_way";
        public static final String TAG_IS_REVERSED = "is_reversed";

        public RailModifierTask() {
            super(0, TYPE);
            this.rail = new Rail(new BlockPos(0, -1145, 0), RailAngle.N, new BlockPos(0, -1145, 10), RailAngle.S, RailType.IRON, TransportMode.TRAIN);
            this.railType = this.rail.railType;
            this.isOneWay = false;
            this.isReversed = false;
            tryCallRailScript();
        }

        public RailModifierTask(int order, String name, Rail rail, boolean isOneWay, boolean isReversed) {
            super(order, name);
            this.rail = rail;
            this.railType = rail.railType;
            this.isOneWay = isOneWay;
            this.isReversed = isReversed;
            tryCallRailScript();
        }

        public RailModifierTask(CompoundTag compoundTag) {
            super(compoundTag);
            Rail parsedRail;
            try {
                final ByteBuf buf = Unpooled.wrappedBuffer(compoundTag.getByteArray(TAG_RAIL).orElse(new byte[0]));
                final FriendlyByteBuf friendlyBuf = new FriendlyByteBuf(buf);
                parsedRail = new Rail(friendlyBuf);
                friendlyBuf.release();
            } catch (Exception e) {
                Main.LOGGER.error("Failed to deserialize rail of RailModifierTask", e);
                parsedRail = new Rail(new BlockPos(0, -1145, 0), RailAngle.N, new BlockPos(0, -1145, 10), RailAngle.S, RailType.IRON, TransportMode.TRAIN);
            }
            this.rail = parsedRail;
            final String railTypeName = compoundTag.getStringOr(TAG_RAIL_TYPE, "");
            RailType parsedRailType = null;
            try {
                parsedRailType = RailType.valueOf(railTypeName);
            } catch (Exception ignored) {
            }
            this.railType = parsedRailType == null ? this.rail.railType : parsedRailType;
            this.isOneWay = compoundTag.getBooleanOr(TAG_IS_ONE_WAY, false);
            this.isReversed = compoundTag.getBooleanOr(TAG_IS_REVERSED, false);
            tryCallRailScript();
        }

        public RailModifierTask(RailModifierTask other) {
            super(other.order, other.name);
            this.rail = copyRail(other.rail);
            this.railType = other.railType;
            this.isOneWay = other.isOneWay;
            this.isReversed = other.isReversed;
        }

        private static Rail copyRail(Rail rail) {
            final ByteBuf buf = Unpooled.buffer();
            final FriendlyByteBuf friendlyBuf = new FriendlyByteBuf(buf);
            rail.writePacket(friendlyBuf);
            final Rail copy = new Rail(friendlyBuf);
            friendlyBuf.release();
            return copy;
        }

        public void tryCallRailScript() {
            final List<cn.zbx1425.mtrsteamloco.data.RailModelRepeater> repeaters = ((RailExtraSupplier) (Object) rail).getRepeaters();
            for (cn.zbx1425.mtrsteamloco.data.RailModelRepeater repeater : repeaters) {
                final String key = repeater.getPrimaryModelTypeKey();
                if (key.isEmpty() || key.equals("null")) continue;
                final RailModelProperties prop = RailModelRegistry.getProperty(key);
                if (prop == null) continue;
                // This fork has no per-model scripts; the model is rendered straight from the registry.
            }
        }

        public void copyFrom(RailModifierTask other) {
            super.copyFrom(other);
            this.rail = copyRail(other.rail);
            this.railType = other.railType;
            isOneWay = other.isOneWay;
            isReversed = other.isReversed;
        }

        @Override
        public CompoundTag toCompoundTag() {
            final CompoundTag compoundTag = super.toCompoundTag();
            compoundTag.putString(TAG_TYPE, TYPE);
            final ByteBuf buf = Unpooled.buffer();
            final FriendlyByteBuf friendlyBuf = new FriendlyByteBuf(buf);
            rail.writePacket(friendlyBuf);
            compoundTag.putByteArray(TAG_RAIL, ByteBufUtil.getBytes(buf));
            friendlyBuf.release();
            compoundTag.putString(TAG_RAIL_TYPE, railType == null ? "" : railType.name());
            compoundTag.putBoolean(TAG_IS_ONE_WAY, isOneWay);
            compoundTag.putBoolean(TAG_IS_REVERSED, isReversed);
            return compoundTag;
        }
    }

    /**
     * Places catenary frames and wires along a rail, following the tangent of the track so that
     * frames are oriented with the track and rigid catenary angles match the curve.
     */
    public static class CatenaryTask extends Task {
        public static final String TYPE = "Catenary";

        /** Name of a {@code BlockCatenaryWithModel.CatenaryModel}, or empty for no frame block. */
        public String frameModel = "CATENARY_LONG";
        /** Name of a {@code CatenaryType}, {@code NONE} for no wire. */
        public String wireType = "CATENARY";
        /** Distance between two catenary frames in blocks, 0 for frames at both ends only. */
        public double interval = 20;
        /** Height of the frames above the track in blocks. */
        public double height = 5.5;
        /** Offset perpendicular to the track in blocks, so the mast stands beside the track. */
        public double lateralOffset = 2.5;
        /** Offset along the track in blocks. */
        public double alongOffset = 0;
        /** Extra downward offset of the wire relative to the frame, in blocks. */
        public double wireHeightOffset = 0;
        /** Extra sideways offset of the wire relative to the frame, in blocks. */
        public double wireLateralOffset = 0;
        /** Vertical radius used by rigid catenary. */
        public double rigidVerticalRadius = 0;
        /** Rotation applied to the placed catenary models, in degrees, for resource pack objects. */
        public double modelRotationX = 0;
        public double modelRotationY = 0;
        public double modelRotationZ = 0;
        /** Rotates the frames 180 degrees, for models whose arm faces the other way. */
        public boolean reverse = false;
        /** Places invisible anchor blocks so the catenary can be edited with the catenary brush later. */
        public boolean placeAnchor = true;

        public static final String TAG_FRAME_MODEL = "frame_model";
        public static final String TAG_WIRE_TYPE = "wire_type";
        public static final String TAG_INTERVAL = "interval";
        public static final String TAG_HEIGHT = "height";
        public static final String TAG_LATERAL_OFFSET = "lateral_offset";
        public static final String TAG_ALONG_OFFSET = "along_offset";
        public static final String TAG_WIRE_HEIGHT_OFFSET = "wire_height_offset";
        public static final String TAG_WIRE_LATERAL_OFFSET = "wire_lateral_offset";
        public static final String TAG_RIGID_VERTICAL_RADIUS = "rigid_vertical_radius";
        public static final String TAG_MODEL_ROTATION_X = "model_rotation_x";
        public static final String TAG_MODEL_ROTATION_Y = "model_rotation_y";
        public static final String TAG_MODEL_ROTATION_Z = "model_rotation_z";
        public static final String TAG_REVERSE = "reverse";
        public static final String TAG_PLACE_ANCHOR = "place_anchor";

        private static final double MIN_SPAN = 1;
        /** Step used for the numeric derivative of the rail curve when computing the tangent. */
        private static final double TANGENT_DELTA = 0.1;

        public CatenaryTask() {
            super(0, TYPE);
        }

        public CatenaryTask(CatenaryTask other) {
            super(other.order, other.name);
            copyFrom(other);
        }

        public CatenaryTask(CompoundTag compoundTag) {
            super(compoundTag);
            frameModel = compoundTag.getStringOr(TAG_FRAME_MODEL, "CATENARY_LONG");
            wireType = compoundTag.getStringOr(TAG_WIRE_TYPE, "CATENARY");
            interval = compoundTag.getDoubleOr(TAG_INTERVAL, 20);
            height = compoundTag.getDoubleOr(TAG_HEIGHT, 5.5);
            lateralOffset = compoundTag.getDoubleOr(TAG_LATERAL_OFFSET, 2.5);
            alongOffset = compoundTag.getDoubleOr(TAG_ALONG_OFFSET, 0);
            wireHeightOffset = compoundTag.getDoubleOr(TAG_WIRE_HEIGHT_OFFSET, 0);
            wireLateralOffset = compoundTag.getDoubleOr(TAG_WIRE_LATERAL_OFFSET, 0);
            rigidVerticalRadius = compoundTag.getDoubleOr(TAG_RIGID_VERTICAL_RADIUS, 0);
            modelRotationX = compoundTag.getDoubleOr(TAG_MODEL_ROTATION_X, 0);
            modelRotationY = compoundTag.getDoubleOr(TAG_MODEL_ROTATION_Y, 0);
            modelRotationZ = compoundTag.getDoubleOr(TAG_MODEL_ROTATION_Z, 0);
            reverse = compoundTag.getBooleanOr(TAG_REVERSE, false);
            placeAnchor = compoundTag.getBooleanOr(TAG_PLACE_ANCHOR, true);
        }

        public void copyFrom(CatenaryTask other) {
            super.copyFrom(other);
            frameModel = other.frameModel;
            wireType = other.wireType;
            interval = other.interval;
            height = other.height;
            lateralOffset = other.lateralOffset;
            alongOffset = other.alongOffset;
            wireHeightOffset = other.wireHeightOffset;
            wireLateralOffset = other.wireLateralOffset;
            rigidVerticalRadius = other.rigidVerticalRadius;
            modelRotationX = other.modelRotationX;
            modelRotationY = other.modelRotationY;
            modelRotationZ = other.modelRotationZ;
            reverse = other.reverse;
            placeAnchor = other.placeAnchor;
        }

        @Override
        public CompoundTag toCompoundTag() {
            final CompoundTag compoundTag = super.toCompoundTag();
            compoundTag.putString(TAG_TYPE, TYPE);
            compoundTag.putString(TAG_FRAME_MODEL, frameModel);
            compoundTag.putString(TAG_WIRE_TYPE, wireType);
            compoundTag.putDouble(TAG_INTERVAL, interval);
            compoundTag.putDouble(TAG_HEIGHT, height);
            compoundTag.putDouble(TAG_LATERAL_OFFSET, lateralOffset);
            compoundTag.putDouble(TAG_ALONG_OFFSET, alongOffset);
            compoundTag.putDouble(TAG_WIRE_HEIGHT_OFFSET, wireHeightOffset);
            compoundTag.putDouble(TAG_WIRE_LATERAL_OFFSET, wireLateralOffset);
            compoundTag.putDouble(TAG_RIGID_VERTICAL_RADIUS, rigidVerticalRadius);
            compoundTag.putDouble(TAG_MODEL_ROTATION_X, modelRotationX);
            compoundTag.putDouble(TAG_MODEL_ROTATION_Y, modelRotationY);
            compoundTag.putDouble(TAG_MODEL_ROTATION_Z, modelRotationZ);
            compoundTag.putBoolean(TAG_REVERSE, reverse);
            compoundTag.putBoolean(TAG_PLACE_ANCHOR, placeAnchor);
            return compoundTag;
        }

        private static class PathPoint {
            private final Vec3 position;
            /** Normalised horizontal direction of travel. */
            private final double dirX;
            private final double dirZ;
            /** Direction of travel in the {@code atan2(dz, dx)} convention used by catenary angles. */
            private final double catenaryAngleDegrees;

            private PathPoint(Vec3 position, double dirX, double dirZ, double catenaryAngleDegrees) {
                this.position = position;
                this.dirX = dirX;
                this.dirZ = dirZ;
                this.catenaryAngleDegrees = catenaryAngleDegrees;
            }
        }

        public void execute(Level world, Rail rail, BlockPos posStart, BlockPos posEnd, RailAngle facingStart, RailAngle facingEnd, Player player) {
            final List<PathPoint> path = buildPath(rail, posStart, posEnd, facingStart, facingEnd);
            if (path.size() < 2) {
                if (player != null) player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.compound_creator.catenary_too_short"));
                return;
            }

            final top.mcmtr.core.data.CatenaryType catenaryType;
            try {
                catenaryType = top.mcmtr.core.data.CatenaryType.valueOf(wireType);
                if (catenaryType == top.mcmtr.core.data.CatenaryType.RIGID_CATENARY && rail == null && player != null) {
                    player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.compound_creator.catenary_no_rail"));
                }
            } catch (Exception e) {
                if (player != null) player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.compound_creator.catenary_bad_wire_type", wireType));
                return;
            }

            final boolean rigid = catenaryType == top.mcmtr.core.data.CatenaryType.RIGID_CATENARY;
            final boolean hasWire = catenaryType != top.mcmtr.core.data.CatenaryType.NONE;
            final BlockPos[] anchors = new BlockPos[path.size()];

            for (int i = 0; i < path.size(); i++) {
                final PathPoint point = path.get(i);
                final Direction facing = facingFor(point, reverse);
                final BlockPos anchorPos = anchorPosition(point);
                // The frame models are masts whose arm runs along their local +Z axis; the block facing
                // can only be one of four directions, so the remaining angle is stored as a model
                // rotation on the catenary node.
                final double exactRotationY = exactModelRotationY(point, facing);
                final double tangentYRot = yRotOf(point.dirX, point.dirZ);
                anchors[i] = anchorPos;

                // A frame block is itself a catenary node, so it can carry the wire; rigid catenary
                // needs its own node block because the angles are stored on that block.
                if (rigid) {
                    // The rigid beam runs along the track, anchored on rigid nodes; decorative frames
                    // are placed above the beam so both can share the same position along the track.
                    if (placeAnchor && canPlace(world, anchorPos)) {
                        world.setBlockAndUpdate(anchorPos, withFacingAndConnected(top.mcmtr.mod.Blocks.RIGID_CATENARY_NODE.get().defaultBlockState(), facing, tangentYRot, hasWire));
                    }
                    final Block frameBlock = frameBlock();
                    final BlockPos framePos = anchorPos.above();
                    if (!frameModel.isEmpty() && canPlace(world, framePos)) {
                        world.setBlockAndUpdate(framePos, withFacingAndConnected(frameBlock.defaultBlockState(), facing, tangentYRot, false));
                        applyModelConfiguration(world, framePos, exactRotationY);
                    }
                } else if (canPlace(world, anchorPos)) {
                    final Block frameBlock = frameBlock();
                    if (frameBlock != null && !frameModel.isEmpty()) {
                        world.setBlockAndUpdate(anchorPos, withFacingAndConnected(frameBlock.defaultBlockState(), facing, tangentYRot, hasWire));
                        applyModelConfiguration(world, anchorPos, exactRotationY);
                    } else if (placeAnchor) {
                        world.setBlockAndUpdate(anchorPos, withFacingAndConnected(top.mcmtr.mod.Blocks.NEW_CATENARY_NODE.get().defaultBlockState(), facing, tangentYRot, hasWire));
                    }
                }
            }

            if (hasWire && rigid) {
                // Rigid catenary is a single continuous beam between the two end nodes; intermediate
                // frames are decorative, so they do not split the beam.
                final PathPoint from = path.get(0);
                final PathPoint to = path.get(path.size() - 1);
                final top.mcmtr.core.data.Position positionStart = toPosition(anchors[0]);
                final top.mcmtr.core.data.Position positionEnd = toPosition(anchors[anchors.length - 1]);
                if (!positionStart.equals(positionEnd) && world instanceof net.minecraft.server.level.ServerLevel) {
                    final top.mcmtr.core.data.RigidCatenary rigidCatenary = new top.mcmtr.core.data.RigidCatenary(positionStart, top.mcmtr.core.tool.Angle.fromAngle((float) from.catenaryAngleDegrees), positionEnd, top.mcmtr.core.tool.Angle.fromAngle((float) to.catenaryAngleDegrees), top.mcmtr.core.data.RigidCatenary.Shape.QUADRATIC, rigidVerticalRadius);
                    top.mcmtr.mod.packet.MSDPacketUpdateData.sendDirectlyToServerRigidCatenary((net.minecraft.server.level.ServerLevel) world, rigidCatenary);
                }
            } else if (hasWire) {
                for (int i = 1; i < anchors.length; i++) {
                    final PathPoint from = path.get(i - 1);
                    final PathPoint to = path.get(i);
                    // the building positions may be snapped to a block, but the wire keeps the exact rail height
                    final top.mcmtr.core.data.OffsetPosition offsetStart = wireOffset(from);
                    final top.mcmtr.core.data.OffsetPosition offsetEnd = wireOffset(to);
                    final top.mcmtr.core.data.Position positionStart = toPosition(anchors[i - 1]);
                    final top.mcmtr.core.data.Position positionEnd = toPosition(anchors[i]);
                    if (positionStart.equals(positionEnd)) continue;

                    if (!(world instanceof net.minecraft.server.level.ServerLevel)) continue;
                    final top.mcmtr.core.data.Catenary catenary = new top.mcmtr.core.data.Catenary(positionStart, positionEnd, offsetStart, offsetEnd, catenaryType);
                    top.mcmtr.mod.packet.MSDPacketUpdateData.sendDirectlyToServerCatenary((net.minecraft.server.level.ServerLevel) world, catenary);
                }
            }

            if (player != null && world instanceof net.minecraft.server.level.ServerLevel) {
                player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.compound_creator.catenary_created", anchors.length, hasWire ? anchors.length - 1 : 0));
            }
        }

        private List<PathPoint> buildPath(Rail rail, BlockPos posStart, BlockPos posEnd, RailAngle facingStart, RailAngle facingEnd) {
            final List<PathPoint> result = new ArrayList<>();
            if (rail != null && rail.getLength() > MIN_SPAN) {
                final double length = rail.getLength();
                final List<Double> distances = new ArrayList<>();
                if (interval <= MIN_SPAN) {
                    distances.add(0D);
                } else {
                    for (double distance = 0; distance < length - MIN_SPAN; distance += Math.max(interval, MIN_SPAN)) {
                        distances.add(distance);
                    }
                }
                distances.add(length);

                double[] previousDirection = new double[]{1, 0};
                double previousCatenaryAngle = 0;
                for (double distance : distances) {
                    final Vec3 position = rail.getPosition(distance);
                    // numeric derivative of the rail curve at this point, so the direction is the real
                    // tangent even on tight curves (chords between anchors would cut the corner)
                    final Vec3 behind = rail.getPosition(Math.max(distance - TANGENT_DELTA, 0));
                    final Vec3 ahead = rail.getPosition(Math.min(distance + TANGENT_DELTA, length));
                    final Vec3 derivative = ahead.subtract(behind);
                    final double[] direction;
                    final double catenaryAngle;
                    if (Math.abs(derivative.x) + Math.abs(derivative.z) > 1.0E-5) {
                        direction = horizontalDirection(derivative);
                        catenaryAngle = catenaryAngleDegrees(derivative);
                    } else {
                        direction = previousDirection;
                        catenaryAngle = previousCatenaryAngle;
                    }
                    result.add(new PathPoint(position, direction[0], direction[1], catenaryAngle));
                    previousDirection = direction;
                    previousCatenaryAngle = catenaryAngle;
                }
            } else {
                // No rail between the two nodes: fall back to a straight line between the node centres,
                // using the angles stored on the nodes for the ends of the catenary.
                final Vec3 start = Vec3.atCenterOf(posStart);
                final Vec3 end = Vec3.atCenterOf(posEnd);
                final double dx = end.x - start.x;
                final double dz = end.z - start.z;
                final double length = Math.sqrt(dx * dx + dz * dz);
                if (length <= MIN_SPAN) return result;

                final double straightDirX = dx / length;
                final double straightDirZ = dz / length;
                final double straightCatenaryAngle = normalizeDegrees(Math.toDegrees(Math.atan2(dz, dx)));

                final List<Double> distances = new ArrayList<>();
                if (interval <= MIN_SPAN) {
                    distances.add(0D);
                } else {
                    for (double distance = 0; distance < length - MIN_SPAN; distance += Math.max(interval, MIN_SPAN)) {
                        distances.add(distance);
                    }
                }
                distances.add(length);

                for (int i = 0; i < distances.size(); i++) {
                    final double distance = distances.get(i);
                    final double ratio = distance / length;
                    final Vec3 position = new Vec3(start.x + dx * ratio, start.y + (end.y - start.y) * ratio, start.z + dz * ratio);
                    final boolean first = i == 0;
                    final boolean last = i == distances.size() - 1;
                    double catenaryAngle = straightCatenaryAngle;
                    if (first && facingStart != null) {
                        catenaryAngle = normalizeDegrees(facingStart.angleDegrees);
                    } else if (last && facingEnd != null) {
                        catenaryAngle = normalizeDegrees(facingEnd.angleDegrees);
                    }
                    result.add(new PathPoint(position, straightDirX, straightDirZ, catenaryAngle));
                }
            }
            return result;
        }

        /** Never overwrite the track itself or build outside of the world. */
        private static boolean canPlace(Level world, BlockPos pos) {
            if (world.isOutsideBuildHeight(pos)) return false;
            final Block existing = world.getBlockState(pos).getBlock();
            return !(existing instanceof mtr.block.BlockNode) && !(existing instanceof mtr.block.BlockFreeNode);
        }

        private BlockPos anchorPosition(PathPoint point) {
            final double perpX = -point.dirZ;
            final double perpZ = point.dirX;
            final double x = point.position.x + point.dirX * alongOffset + perpX * lateralOffset;
            final double y = point.position.y + height;
            final double z = point.position.z + point.dirZ * alongOffset + perpZ * lateralOffset;
            return new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
        }

        private top.mcmtr.core.data.OffsetPosition wireOffset(PathPoint point) {
            final double perpX = -point.dirZ;
            final double perpZ = point.dirX;
            return new top.mcmtr.core.data.OffsetPosition(perpX * wireLateralOffset, wireHeightOffset, perpZ * wireLateralOffset);
        }

        private static top.mcmtr.core.data.Position toPosition(BlockPos blockPos) {
            return new top.mcmtr.core.data.Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        /** Name of the built in catenary model block matching {@link #frameModel}, or null for resource pack objects. */
        private top.mcmtr.mod.blocks.BlockCatenaryWithModel.CatenaryModel builtInModel() {
            if (frameModel == null || frameModel.isEmpty()) return null;
            try {
                return top.mcmtr.mod.blocks.BlockCatenaryWithModel.CatenaryModel.valueOf(frameModel.toUpperCase(java.util.Locale.ENGLISH));
            } catch (Exception ignored) {
                return null;
            }
        }

        /** Object id of a resource pack / eye candy model, or null when a built in model is used. */
        private String customModelId() {
            if (frameModel == null || frameModel.isEmpty() || builtInModel() != null) return null;
            return frameModel;
        }

        private Block frameBlock() {
            final top.mcmtr.mod.blocks.BlockCatenaryWithModel.CatenaryModel model = builtInModel();
            // any resource pack object is rendered by the same catenary node block, its block entity stores the object id
            return model == null ? top.mcmtr.mod.Blocks.CATENARY_WITH_LONG.get() : frameBlock(model);
        }

        private void applyModelConfiguration(Level world, BlockPos pos, double exactRotationY) {
            if (!(world.getBlockEntity(pos) instanceof top.mcmtr.mod.blocks.BlockCatenaryWithModel.BlockCatenaryWithModelEntity)) return;
            final top.mcmtr.mod.blocks.BlockCatenaryWithModel.BlockCatenaryWithModelEntity blockEntity = (top.mcmtr.mod.blocks.BlockCatenaryWithModel.BlockCatenaryWithModelEntity) world.getBlockEntity(pos);
            final String customModel = customModelId();
            if (customModel != null) {
                blockEntity.setModelId(customModel);
            }
            blockEntity.setOffsetPosition(new top.mcmtr.core.data.OffsetPosition(0, 0, 0), new top.mcmtr.core.data.OffsetPosition(modelRotationX, exactRotationY + modelRotationY, modelRotationZ));
        }

        /**
         * The renderer rotates the model by {@code 180 - facing.toYRot()}, so this offset makes the
         * model point exactly along the tangent perpendicular, even on curves.
         */
        private double exactModelRotationY(PathPoint point, Direction facing) {
            final double[] arm = armDirection(point);
            final double armTarget = yRotOf(arm[0], arm[1]);
            // the renderer applies 180 - facing.toYRot() + rotationY, and the model's local +Z axis
            // ends up at -(180 - facing.toYRot() + rotationY), so solving for the desired arm direction:
            return normalizeDegrees(-armTarget - 180 + facing.toYRot());
        }

        private static Block frameBlock(top.mcmtr.mod.blocks.BlockCatenaryWithModel.CatenaryModel model) {
            switch (model) {
                case CATENARY_SHORT:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_SHORT.get();
                case CATENARY_LONG_TOP:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_LONG_TOP.get();
                case CATENARY_SHORT_TOP:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_SHORT_TOP.get();
                case CATENARY_LONG_COUNTERWEIGHT:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_LONG_COUNTERWEIGHT.get();
                case CATENARY_LONG_COUNTERWEIGHT_MIRROR:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR.get();
                case CATENARY_SHORT_COUNTERWEIGHT:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_SHORT_COUNTERWEIGHT.get();
                case CATENARY_SHORT_COUNTERWEIGHT_MIRROR:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR.get();
                default:
                    return top.mcmtr.mod.Blocks.CATENARY_WITH_LONG.get();
            }
        }

        private static BlockState withFacingAndConnected(BlockState state, Direction facing, double tangentYRot, boolean connected) {
            BlockState result = state;
            if (result.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                result = result.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
            } else if (result.hasProperty(BlockStateProperties.FACING)) {
                result = result.setValue(BlockStateProperties.FACING, facing);
            }
            if (result.hasProperty(top.mcmtr.mod.blocks.BlockRigidCatenaryNode.FACING)) {
                // the rigid catenary node stores the direction the wire leaves it, i.e. the track tangent
                final int quadrant = top.mcmtr.core.tool.Angle.getQuadrant((float) tangentYRot, true);
                result = result.setValue(top.mcmtr.mod.blocks.BlockRigidCatenaryNode.FACING, quadrant % 8 >= 4)
                        .setValue(top.mcmtr.mod.blocks.BlockRigidCatenaryNode.IS_45, quadrant % 4 >= 2)
                        .setValue(top.mcmtr.mod.blocks.BlockRigidCatenaryNode.IS_22_5, quadrant % 2 >= 1);
            }
            if (result.hasProperty(top.mcmtr.mod.blocks.BlockNodeBase.IS_CONNECTED)) {
                result = result.setValue(top.mcmtr.mod.blocks.BlockNodeBase.IS_CONNECTED, connected);
            }
            return result;
        }

        private static double[] horizontalDirection(Vec3 direction) {
            final double length = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
            return length < 1.0E-6 ? new double[]{1, 0} : new double[]{direction.x / length, direction.z / length};
        }

        /** Block yaw (as used by {@code Direction#toYRot}) of a horizontal direction, in degrees. */
        private static double yRotOf(double x, double z) {
            return normalizeDegrees(Math.toDegrees(Math.atan2(-x, z)));
        }

        /** Nearest horizontal block direction to a horizontal vector. */
        private static Direction nearestHorizontal(double x, double z) {
            Direction best = Direction.NORTH;
            double bestDot = Double.NEGATIVE_INFINITY;
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final double dot = direction.getStepX() * x + direction.getStepZ() * z;
                if (dot > bestDot) {
                    bestDot = dot;
                    best = direction;
                }
            }
            return best;
        }

        /**
         * Frames are perpendicular to the track tangent, so their arm crosses the track and the wire
         * can run along the tangent direction.
         */
        /** Direction the frame arm points to: from the frame back towards the track centre. */
        private double[] armDirection(PathPoint point) {
            final double perpX = -point.dirZ;
            final double perpZ = point.dirX;
            // a frame placed with a positive lateral offset sits on the +perpendicular side, so its arm
            // reaches back along -perpendicular towards the track, and vice versa
            final double sideSign = lateralOffset >= 0 ? -1 : 1;
            final double armX = reverse ? -perpX * sideSign : perpX * sideSign;
            final double armZ = reverse ? -perpZ * sideSign : perpZ * sideSign;
            return new double[]{armX, armZ};
        }

        private Direction facingFor(PathPoint point, boolean reverse) {
            final double[] arm = armDirection(point);
            return nearestHorizontal(arm[0], arm[1]);
        }

        private static double catenaryAngleDegrees(Vec3 direction) {
            return normalizeDegrees(Math.toDegrees(Math.atan2(direction.z, direction.x)));
        }

        private static double normalizeDegrees(double degrees) {
            final double result = degrees % 360;
            return result < 0 ? result + 360 : result;
        }
    }

    public static class SliceAction extends Rail.RailActions {
        public final SliceTask task;
        public double[] starts;
        public int index;
        private int width;
        private int height;
        private double distance;
        private final Level world;
        private final UUID uuid;
        private final String playerName;
        private final Rail rail;
        private final double length;
        private final Set<BlockPos> blacklistedPos = new HashSet<>();
        private Vec3 last;

        private final double INCREMENT;

        public SliceAction(Level world, Player player, Rail rail, SliceTask task) {
            super(world, player, null, rail, 0, 0, null);
            this.world = world;
            uuid = player.getUUID();
            playerName = player.getName().getString();
            this.rail = rail;
            this.task = task;
            index = 0;
            length = rail.getLength();
            width = task.width;
            height = task.height;
            INCREMENT = Math.max(task.increment, 0.1D);

            if (task.interval == null || task.length == null) {
                starts = new double[]{task.start};
            } else {
                double temp = task.start;
                final double count = task.length + task.interval;
                final List<Double> list = new ArrayList<>();
                while (temp + count < length) {
                    list.add(temp);
                    temp += count;
                }
                starts = list.stream().mapToDouble(Double::doubleValue).toArray();
            }
            if (starts.length == 0) starts = new double[]{task.start};
            distance = starts[0];
            last = rail.getPosition(starts[0]);
        }

        @Override
        public boolean build() {
            final long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < 2) {
                if (index >= starts.length) {
                    showProgressMessage(100);
                    return true;
                }

                if (distance >= starts[index] + (task.length == null ? length : task.length)) {
                    index++;
                    if (index >= starts.length) {
                        showProgressMessage(100);
                        return true;
                    }
                    distance = starts[index];
                    last = rail.getPosition(starts[index]);
                    continue;
                }
                distance += INCREMENT;
                if (distance >= (length - 0.1)) {
                    showProgressMessage(100);
                    return true;
                }
                final Vec3 next = rail.getPosition(distance);

                final Matrix4f mat = new Matrix4f();
                float yaw = 0;
                mat.translate((float) last.x, (float) last.y, (float) last.z);
                if (task.useYaw) {
                    yaw = (float) Mth.atan2(next.x - last.x, next.z - last.z);
                    mat.rotateY(yaw);
                }
                if (task.usePitch) {
                    final float pitch = (float) Mth.atan2(next.y - last.y, (float) Math.sqrt((next.x - last.x) * (next.x - last.x) + (next.z - last.z) * (next.z - last.z)));
                    mat.rotateX(pitch);
                }
                if (task.useRoll) {
                    final float roll = RailExtraSupplier.getRollAngle(rail, distance - INCREMENT / 2);
                    mat.rotateZ(roll);
                }

                last = next;

                mat.translate(width / 2.0F - 0.5F, height / 2.0F - 0.5F, 0);

                for (int i = 0; i < height; i++) {
                    for (int j = 0; j < width; j++) {
                        final int index = i * width + j;
                        if (index >= task.lumps.size()) break;
                        final Lump lump = task.lumps.get(index);
                        BlockState state = lump.blockState;
                        final Vector3f pos = mat.getTranslationPart();
                        mat.translate(-1.0F, 0, 0);
                        final BlockPos blockPos = new BlockPos((int) Math.floor(pos.x()), (int) Math.floor(pos.y()), (int) Math.floor(pos.z()));
                        if (!world.getBlockState(blockPos).isAir() && !lump.replacement) continue;
                        if (state == null) continue;
                        if (blacklistedPos.contains(blockPos)) continue;
                        if (!canPlace(world, blockPos)) continue;

                        if (state.hasProperty(BlockStateProperties.FACING)) {
                            state = state.setValue(BlockStateProperties.FACING, rotateDirection(state.getValue(BlockStateProperties.FACING), yaw));
                        } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotateDirection(state.getValue(BlockStateProperties.HORIZONTAL_FACING), yaw));
                        } else if (state.hasProperty(BlockStateProperties.FACING_HOPPER)) {
                            state = state.setValue(BlockStateProperties.FACING_HOPPER, rotateDirection(state.getValue(BlockStateProperties.FACING_HOPPER), yaw));
                        }
                        world.setBlockAndUpdate(blockPos, state);
                        blacklistedPos.add(blockPos);
                    }
                    mat.translate(width, -1.0F, 0);
                }
            }

            showProgressMessage(RailwayData.round(100 * distance / length, 1));
            return false;
        }

        private Direction rotateDirection(Direction dir, float yaw) {
            if (dir == Direction.UP || dir == Direction.DOWN) return dir;
            final double d = dir.toYRot() + Math.toDegrees(yaw) + 180;
            return Direction.fromYRot(d);
        }

        private void showProgressMessage(float percentage) {
            final Player player = world.getPlayerByUUID(uuid);
            if (player != null) {
                player.sendOverlayMessage(Text.translatable("gui.mtrsteamloco.percentage_complete_slice", percentage));
            }
        }

        private static boolean canPlace(Level world, BlockPos pos) {
            return world.getBlockEntity(pos) == null && !(world.getBlockState(pos).getBlock() instanceof BlockNode);
        }

        @Override
        public void writePacket(FriendlyByteBuf packet) {
            packet.writeLong(id);
            packet.writeUtf(playerName);
            packet.writeFloat(RailwayData.round(length, 1));
            packet.writeUtf("gui.mtrsteamloco.compound_creator.slice_task");
            packet.writeUtf("rail_action_slice");
            packet.writeInt(0x47fec4);
        }
    }
}

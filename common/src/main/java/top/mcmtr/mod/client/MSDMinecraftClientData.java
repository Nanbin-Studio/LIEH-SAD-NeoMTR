package top.mcmtr.mod.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.MSDClientData;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.mod.blocks.BlockRigidCatenaryNode;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class MSDMinecraftClientData extends MSDClientData {

	public final Object2ObjectOpenHashMap<String, CatenaryWrapper> catenaryWrapperList = new Object2ObjectOpenHashMap<>();
	public final Object2ObjectOpenHashMap<String, RigidCatenaryWrapper> rigidCatenaryWrapperList = new Object2ObjectOpenHashMap<>();

	private static MSDMinecraftClientData instance = new MSDMinecraftClientData();

	@Override
	public void sync() {
		super.sync();
		checkAndRemoveFromMap(catenaryWrapperList, catenaries, Catenary::getHexId);
		checkAndRemoveFromMap(rigidCatenaryWrapperList, rigidCatenaries, RigidCatenary::getHexId);
		positionsToCatenary.forEach((startPosition, catenaryMap) -> catenaryMap.forEach((endPosition, catenary) -> {
			final String hexId = catenary.getHexId();
			final CatenaryWrapper catenaryWrapper = catenaryWrapperList.get(hexId);
			if (catenaryWrapper == null) {
				catenaryWrapperList.put(hexId, new CatenaryWrapper(catenary, hexId, startPosition, endPosition));
			} else {
				catenaryWrapper.catenary = catenary;
			}
		}));
		positionsToRigidCatenary.forEach((startPosition, rigidCatenaryMap) -> rigidCatenaryMap.forEach((endPosition, rigidCatenary) -> {
			final String hexId = rigidCatenary.getHexId();
			final RigidCatenaryWrapper rigidCatenaryWrapper = rigidCatenaryWrapperList.get(hexId);
			if (rigidCatenaryWrapper == null) {
				rigidCatenaryWrapperList.put(hexId, new RigidCatenaryWrapper(rigidCatenary, hexId, startPosition, endPosition));
			} else {
				rigidCatenaryWrapper.rigidCatenary = rigidCatenary;
			}
		}));
	}

	public void clean() {
		final Minecraft minecraft = Minecraft.getInstance();
		final LocalPlayer player = minecraft.player;
		if (player != null) {
			final Position position = new Position(player.getBlockX(), player.getBlockY(), player.getBlockZ());
			final int requestRadius = minecraft.options.renderDistance().get() * 16;
			catenaries.removeIf(catenary -> !catenary.closeTo(position, requestRadius));
			rigidCatenaries.removeIf(rigidCatenary -> !rigidCatenary.closeTo(position, requestRadius));
			sync();
		}
	}

	@Nullable
	public RigidCatenary getFacingRigidCatenary(BlockPos blockPos) {
		final Minecraft minecraft = Minecraft.getInstance();
		final ClientLevel clientLevel = minecraft.level;
		final LocalPlayer player = minecraft.player;
		if (clientLevel == null || player == null) {
			return null;
		}

		if (clientLevel.getBlockState(blockPos).getBlock() instanceof BlockRigidCatenaryNode) {
			final float playerAngle = player.getYRot() + 90;
			final RigidCatenary[] closestRigidCatenary = {null};
			final double[] closestAngle = {720};
			positionsToRigidCatenary.getOrDefault(new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ()), new Object2ObjectOpenHashMap<>()).forEach((endPosition, rigidCatenary) -> {
				final double angle = Math.abs(Math.toDegrees(Math.atan2(endPosition.getZ() - blockPos.getZ(), endPosition.getX() - blockPos.getX())) - playerAngle) % 360;
				final double clampedAngle = angle > 180 ? 360 - angle : angle;
				if (clampedAngle < closestAngle[0]) {
					closestRigidCatenary[0] = rigidCatenary;
					closestAngle[0] = clampedAngle;
				}
			});
			return closestRigidCatenary[0];
		}
		return null;
	}

	public static MSDMinecraftClientData getInstance() {
		return instance;
	}

	public static void reset() {
		instance = new MSDMinecraftClientData();
	}

	private static <T, U, V> void checkAndRemoveFromMap(Map<T, U> map, ObjectSet<V> dataSet, Function<V, T> getId) {
		final ObjectArraySet<T> idSet = dataSet.stream().map(getId).collect(Collectors.toCollection(ObjectArraySet::new));
		final java.util.List<T> idsToRemove = new java.util.ArrayList<>();
		map.keySet().forEach(id -> {
			if (!idSet.contains(id)) {
				idsToRemove.add(id);
			}
		});
		idsToRemove.forEach(map::remove);
	}

	public static class CatenaryWrapper {

		public boolean shouldRender;
		public final String hexId;
		public final Vec3 startVector;
		public final Vec3 endVector;
		private Catenary catenary;

		private CatenaryWrapper(Catenary catenary, String hexId, Position startPosition, Position endPosition) {
			this.catenary = catenary;
			this.hexId = hexId;
			startVector = new Vec3(
					Math.min(startPosition.getX(), endPosition.getX()),
					Math.min(startPosition.getY(), endPosition.getY()),
					Math.min(startPosition.getZ(), endPosition.getZ())
			);
			endVector = new Vec3(
					Math.max(startPosition.getX(), endPosition.getX()),
					Math.max(startPosition.getY(), endPosition.getY()),
					Math.max(startPosition.getZ(), endPosition.getZ())
			);
		}

		public Catenary getCatenary() {
			return catenary;
		}
	}

	public static class RigidCatenaryWrapper {

		public boolean shouldRender;
		public final String hexId;
		public final Vec3 startVector;
		public final Vec3 endVector;
		private RigidCatenary rigidCatenary;

		public RigidCatenaryWrapper(RigidCatenary rigidCatenary, String hexId, Position startPosition, Position endPosition) {
			this.rigidCatenary = rigidCatenary;
			this.hexId = hexId;
			this.startVector = new Vec3(
					Math.min(startPosition.getX(), endPosition.getX()),
					Math.min(startPosition.getY(), endPosition.getY()),
					Math.min(startPosition.getZ(), endPosition.getZ())
			);
			this.endVector = new Vec3(
					Math.max(startPosition.getX(), endPosition.getX()),
					Math.max(startPosition.getY(), endPosition.getY()),
					Math.max(startPosition.getZ(), endPosition.getZ())
			);
		}

		public RigidCatenary getRigidCatenary() {
			return rigidCatenary;
		}
	}
}

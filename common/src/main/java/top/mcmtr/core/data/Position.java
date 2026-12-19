package top.mcmtr.core.data;

import it.unimi.dsi.fastutil.objects.ObjectSet;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.serializer.SerializedDataBaseWithId;
import top.mcmtr.core.serializer.WriterBase;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.core.tool.Vector;

import java.util.Objects;

public class Position implements SerializedDataBaseWithId, Comparable<Position> {

	private final long x;
	private final long y;
	private final long z;

	public Position(long x, long y, long z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public Position(ReaderBase readerBase) {
		x = readerBase.getLong("x", 0);
		y = readerBase.getLong("y", 0);
		z = readerBase.getLong("z", 0);
		updateData(readerBase);
	}

	public Position(Vector railPosition) {
		this((long) Math.floor(railPosition.x()), (long) Math.floor(railPosition.y()), (long) Math.floor(railPosition.z()));
	}

	public long getX() {
		return x;
	}

	public long getY() {
		return y;
	}

	public long getZ() {
		return z;
	}

	public Position offset(long offsetX, long offsetY, long offsetZ) {
		return offsetX == 0 && offsetY == 0 && offsetZ == 0 ? this : new Position(x + offsetX, y + offsetY, z + offsetZ);
	}

	public Position offset(Position position) {
		return offset(position.x, position.y, position.z);
	}

	public long manhattanDistance(Position position) {
		return Math.abs(position.x - x) + Math.abs(position.y - y) + Math.abs(position.z - z);
	}

	public boolean inArea(Position position1, Position position2) {
		return Utilities.isBetween(this, position1, position2, 0);
	}

	@Override
	public void updateData(ReaderBase readerBase) {
	}

	@Override
	public void serializeData(WriterBase writerBase) {
		writerBase.writeLong("x", x);
		writerBase.writeLong("y", y);
		writerBase.writeLong("z", z);
	}

	@Override
	public String getHexId() {
		return String.format("%s-%s-%s", Utilities.numberToPaddedHexString(x), Utilities.numberToPaddedHexString(y), Utilities.numberToPaddedHexString(z));
	}

	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof Position) {
			return x == ((Position) obj).x && y == ((Position) obj).y && z == ((Position) obj).z;
		}
		return super.equals(obj);
	}

	@Override
	public int hashCode() {
		return Objects.hash(x, y, z);
	}

	@Override
	public int compareTo(Position position) {
		if (equals(position)) {
			return 0;
		}
		return x > position.x ? 1 : x < position.x ? -1 : y > position.y ? 1 : y < position.y ? -1 : z > position.z ? 1 : -1;
	}

	@Override
	public String toString() {
		return "x: " + x + "\ny: " + y + "\nz: " + z + "\n";
	}
}

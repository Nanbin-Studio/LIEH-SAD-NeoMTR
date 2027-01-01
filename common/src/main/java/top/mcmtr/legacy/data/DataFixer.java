package top.mcmtr.legacy.data;

import top.mcmtr.core.data.Position;

/**
 * Reads positions stored by old versions of the mod, which packed x/y/z into a single long.
 */
public final class DataFixer {

	private static final int PACKED_X_LENGTH = 26;
	private static final int SIZE_BITS_X = PACKED_X_LENGTH;
	private static final int SIZE_BITS_Z = PACKED_X_LENGTH;
	private static final int SIZE_BITS_Y = 64 - SIZE_BITS_X - SIZE_BITS_Z;
	private static final int BIT_SHIFT_X = SIZE_BITS_Y + SIZE_BITS_Z;
	private static final int BIT_SHIFT_Z = SIZE_BITS_Y;

	public static Position fromLong(long packedPos) {
		return new Position(unpackLongX(packedPos), unpackLongY(packedPos), unpackLongZ(packedPos));
	}

	private static int unpackLongX(long packedPos) {
		return (int) (packedPos << 64 - BIT_SHIFT_X - SIZE_BITS_X >> 64 - SIZE_BITS_X);
	}

	private static int unpackLongY(long packedPos) {
		return (int) (packedPos << 64 - SIZE_BITS_Y >> 64 - SIZE_BITS_Y);
	}

	private static int unpackLongZ(long packedPos) {
		return (int) (packedPos << 64 - BIT_SHIFT_Z - SIZE_BITS_Z >> 64 - SIZE_BITS_Z);
	}
}

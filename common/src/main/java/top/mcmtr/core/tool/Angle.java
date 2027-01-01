package top.mcmtr.core.tool;

public enum Angle {
	E(0),
	SEE(22.5F),
	SE(45),
	SSE(67.5F),
	S(90),
	SSW(112.5F),
	SW(135),
	SWW(157.5F),
	W(180),
	NWW(202.5F),
	NW(225),
	NNW(247.5F),
	N(270),
	NNE(292.5F),
	NE(315),
	NEE(337.5F);

	public final float angleDegrees;
	public final double angleRadians;
	public final double sin;
	public final double cos;
	public final double tan;
	public final double halfTan;
	private static final int DEGREES_IN_CIRCLE = 360;
	private static final int QUADRANTS;
	private static final float ANGLE_INCREMENT;

	Angle(float angleDegrees) {
		this.angleDegrees = normalizeAngle(angleDegrees);
		angleRadians = Math.toRadians(this.angleDegrees);
		sin = Math.sin(angleRadians);
		cos = Math.cos(angleRadians);
		tan = Math.tan(angleRadians);
		halfTan = Math.tan(angleRadians / 2);
	}

	public Angle getOpposite() {
		return values()[(ordinal() + QUADRANTS / 2) % QUADRANTS];
	}

	public Angle getClosest45() {
		switch (this) {
			case NNW:
			case NNE:
				return N;
			case SEE:
			case NEE:
				return E;
			case SSE:
			case SSW:
				return S;
			case SWW:
			case NWW:
				return W;
			default:
				return this;
		}
	}

	public Angle add(Angle angle) {
		return fromAngle(angleDegrees + angle.angleDegrees);
	}

	public Angle sub(Angle angle) {
		return fromAngle(angleDegrees - angle.angleDegrees);
	}

	public boolean isParallel(Angle angle) {
		return this == angle || this == angle.getOpposite();
	}

	public boolean similarFacing(float newAngleDegrees) {
		return similarFacing(angleDegrees, newAngleDegrees);
	}

	public static boolean similarFacing(float angleDegrees1, float angleDegrees2) {
		return Math.abs(normalizeAngle(angleDegrees1 - angleDegrees2)) < 90;
	}

	public static int getQuadrant(float angleDegrees, boolean include225) {
		final int factor = include225 ? 1 : 2;
		return Math.round((normalizeAngle(angleDegrees) + 360F) / ANGLE_INCREMENT / factor) % (QUADRANTS / factor);
	}

	public static Angle fromAngle(float angleDegrees) {
		return values()[getQuadrant(angleDegrees, true)];
	}

	private static float normalizeAngle(float angleDegrees) {
		int additional = 0;
		while (angleDegrees + additional < -180) {
			additional += DEGREES_IN_CIRCLE;
		}
		while (angleDegrees + additional >= 180) {
			additional -= DEGREES_IN_CIRCLE;
		}
		return angleDegrees + additional;
	}

	static {
		QUADRANTS = values().length;
		ANGLE_INCREMENT = 360F / QUADRANTS;
	}
}

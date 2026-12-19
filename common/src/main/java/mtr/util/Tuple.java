package mtr.util;

/**
 * Plain two-value holder.
 * <p>
 * Vanilla {@code mtr.util.Tuple} was removed in 26.3, so MTR carries its own copy to
 * stay source-compatible across supported Minecraft versions.
 */
public class Tuple<A, B> {

	private A a;
	private B b;

	public Tuple(A a, B b) {
		this.a = a;
		this.b = b;
	}

	public A getA() {
		return a;
	}

	public void setA(A a) {
		this.a = a;
	}

	public B getB() {
		return b;
	}

	public void setB(B b) {
		this.b = b;
	}
}

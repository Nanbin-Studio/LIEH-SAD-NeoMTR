package cn.zbx1425.sowcer.batch;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.vertex.VertexFormat;
#else
import com.mojang.blaze3d.vertex.VertexFormat;
#endif

public enum BatchType {

	REGULAR(DefaultVertexFormat.ENTITY),
	INSTANCED(DefaultVertexFormat.ENTITY); // TODO: Workarounds for baked mesh. Cannot to determine runtime instanced state.

	private final VertexFormat format;

	BatchType(VertexFormat format) {
		this.format = format;
	}

	public VertexFormat getFormat() {
		return format;
	}
}

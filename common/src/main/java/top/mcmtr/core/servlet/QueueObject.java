package top.mcmtr.core.servlet;

import org.jspecify.annotations.Nullable;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.serializer.WriterBase;

import java.util.function.Consumer;

public final class QueueObject {

	public final String key;
	public final SerializedDataBase data;
	@Nullable
	private final Consumer<SerializedDataBase> callback;

	public <T extends SerializedDataBase> QueueObject(String key, SerializedDataBase data, @Nullable Consumer<T> callback, @Nullable Class<T> responseDataClass) {
		this.key = key;
		this.data = data;
		this.callback = callback == null || responseDataClass == null ? null : serializedDataBase -> {
			if (responseDataClass.isInstance(serializedDataBase)) {
				callback.accept(responseDataClass.cast(serializedDataBase));
			}
		};
	}

	public void runCallback(@Nullable SerializedDataBase data) {
		if (callback != null) {
			callback.accept(data == null ? new SerializedDataBase() {

				@Override
				public void updateData(ReaderBase readerBase) {
				}

				@Override
				public void serializeData(WriterBase writerBase) {
				}
			} : data);
		}
	}
}

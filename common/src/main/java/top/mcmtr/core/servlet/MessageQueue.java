package top.mcmtr.core.servlet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.LinkedBlockingDeque;
import java.util.function.Consumer;

public final class MessageQueue<T> {

	private static final Logger LOGGER = LogManager.getLogger("MSD-MessageQueue");

	private final LinkedBlockingDeque<T> linkedBlockingDeque = new LinkedBlockingDeque<>();

	public void put(T object) {
		try {
			linkedBlockingDeque.put(object);
		} catch (InterruptedException e) {
			LOGGER.error("", e);
		}
	}

	public void process(Consumer<T> callback) {
		T object;
		while ((object = linkedBlockingDeque.poll()) != null) {
			callback.accept(object);
		}
	}
}

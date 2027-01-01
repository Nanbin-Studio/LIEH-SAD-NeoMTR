package top.mcmtr.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.mcmtr.core.servlet.QueueObject;
import top.mcmtr.core.tool.Utilities;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import top.mcmtr.core.simulation.MSDSimulator;

import org.jspecify.annotations.Nullable;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class MSDMain {
    private final ObjectImmutableList<MSDSimulator> simulators;
    private final ScheduledExecutorService scheduledExecutorService;
    public static final int MILLISECONDS_PER_TICK = 10;
    public static final Logger MSD_CORE_LOG = LogManager.getLogger("MSD_SERVER_LOGGER");

    public MSDMain(Path rootPath, boolean threadedSimulation, String... dimensions) {
        final ObjectArrayList<MSDSimulator> tempSimulators = new ObjectArrayList<>();

        MSD_CORE_LOG.info("MSD server Loading files...");
        for (final String dimension : dimensions) {
            tempSimulators.add(new MSDSimulator(dimension, rootPath));
        }

        simulators = new ObjectImmutableList<>(tempSimulators);

        if (threadedSimulation) {
            // Daemon threads: simulation is stopped and saved explicitly, but must never keep the
            // JVM alive when the game closes (non-daemon workers trip the client shutdown watchdog).
            scheduledExecutorService = Executors.newScheduledThreadPool(simulators.size(), runnable -> {
                final Thread thread = new Thread(runnable, "MSD Simulator");
                thread.setDaemon(true);
                return thread;
            });
            simulators.forEach(simulator -> scheduledExecutorService.scheduleAtFixedRate(simulator::tick, 0, MILLISECONDS_PER_TICK, TimeUnit.MILLISECONDS));
        } else {
            scheduledExecutorService = null;
        }

        MSD_CORE_LOG.info("MSD server started with dimensions {}", Arrays.toString(dimensions));
    }

    public void manualTick() {
        simulators.forEach(MSDSimulator::tick);
    }

    public void sendMessageC2S(@Nullable Integer worldIndex, QueueObject queueObject) {
        if (worldIndex == null) {
            simulators.forEach(simulator -> simulator.sendMessageC2S(queueObject));
        } else if (worldIndex >= 0 && worldIndex < simulators.size()) {
            simulators.get(worldIndex).sendMessageC2S(queueObject);
        }
    }

    public void save() {
        simulators.forEach(MSDSimulator::save);
    }

    public void stop() {
        MSD_CORE_LOG.info("MSD stopping...");
        if (scheduledExecutorService != null) {
            scheduledExecutorService.shutdown();
            Utilities.awaitTermination(scheduledExecutorService);
        }
        MSD_CORE_LOG.info("MSD starting full save...");
        simulators.forEach(MSDSimulator::stop);
        MSD_CORE_LOG.info("MSD stopped");
    }
}
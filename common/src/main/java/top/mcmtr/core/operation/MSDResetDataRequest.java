package top.mcmtr.core.operation;

import top.mcmtr.core.data.Position;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.serializer.SerializedDataBase;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.MSDData;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.core.generated.operation.MSDResetDataRequestSchema;

import org.jspecify.annotations.Nullable;

public final class MSDResetDataRequest extends MSDResetDataRequestSchema {
    private final MSDData data;

    public MSDResetDataRequest(MSDData data) {
        super();
        this.data = data;
    }

    public MSDResetDataRequest(ReaderBase readerBase, MSDData data) {
        super(readerBase);
        this.data = data;
        updateData(readerBase);
    }

    public MSDResetDataRequest addCatenaryNodePosition(Position position) {
        catenaryNodePositions.add(position);
        return this;
    }

    public MSDResetDataRequest addOffsetPosition(OffsetPosition offsetPosition) {
        offsetPositions.add(offsetPosition);
        return this;
    }

    public MSDResetDataResponse reset() {
        MSDResetDataResponse resetDataResponse = new MSDResetDataResponse(data);
        catenaryNodePositions.forEach(catenaryNodePosition ->
                data.positionsToCatenary.getOrDefault(catenaryNodePosition, new Object2ObjectOpenHashMap<>()).values().forEach(catenary -> {
                    Catenary newCatenary = catenary.getPosition1().equals(catenaryNodePosition) ?
                            new Catenary(catenary.getPosition1(), catenary.getPosition2(), offsetPositions.isEmpty() ? catenary.getOffsetPositionStart() : offsetPositions.get(0), catenary.getOffsetPositionEnd(), catenary.getCatenaryType()) :
                            new Catenary(catenary.getPosition1(), catenary.getPosition2(), catenary.getOffsetPositionStart(), offsetPositions.isEmpty() ? catenary.getOffsetPositionEnd() : offsetPositions.get(0), catenary.getCatenaryType());
                    update(newCatenary, data.catenaryIdMap.get(catenary.getHexId()), data.catenaries, resetDataResponse.getCatenaries());
                }));
        data.sync();
        return resetDataResponse;
    }

    private static <T extends SerializedDataBase> void update(T newData, @Nullable T existingData, ObjectSet<T> dataSet, ObjectArrayList<T> dataToUpdate) {
        if (existingData != null) {
            dataSet.remove(existingData);
        }
        dataSet.add(newData);
        dataToUpdate.add(newData);
    }
}
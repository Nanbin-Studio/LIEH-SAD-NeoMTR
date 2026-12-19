package top.mcmtr.core.operation;

import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.serializer.SerializedDataBase;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.MSDData;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.core.generated.operation.MSDUpdateDataRequestSchema;

import org.jspecify.annotations.Nullable;

public final class MSDUpdateDataRequest extends MSDUpdateDataRequestSchema {
    private final MSDData data;

    public MSDUpdateDataRequest(MSDData data) {
        this.data = data;
    }

    public MSDUpdateDataRequest(ReaderBase readerBase, MSDData data) {
        super(readerBase);
        this.data = data;
        updateData(readerBase);
    }

    public MSDUpdateDataRequest addCatenary(Catenary catenary) {
        catenaries.add(catenary);
        return this;
    }

    public MSDUpdateDataRequest addRigidCatenary(RigidCatenary rigidCatenary) {
        rigidCatenaries.add(rigidCatenary);
        return this;
    }

    public MSDUpdateDataResponse update() {
        final MSDUpdateDataResponse updateDataResponse = new MSDUpdateDataResponse(data);
        catenaries.forEach(catenary -> update(catenary, data.catenaryIdMap.get(catenary.getHexId()), data.catenaries, updateDataResponse.getCatenaries()));
        rigidCatenaries.forEach(rigidCatenary -> update(rigidCatenary, data.rigidCatenaryIdMap.get(rigidCatenary.getHexId()), data.rigidCatenaries, updateDataResponse.getRigidCatenaries()));
        data.sync();
        return updateDataResponse;
    }

    private static <T extends SerializedDataBase> void update(T newData, @Nullable T existingData, ObjectSet<T> dataSet, ObjectArrayList<T> dataToUpdate) {
        if (existingData != null) {
            dataSet.remove(existingData);
        }
        dataSet.add(newData);
        dataToUpdate.add(newData);
    }
}
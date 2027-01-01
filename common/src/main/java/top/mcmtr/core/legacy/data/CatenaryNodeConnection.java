package top.mcmtr.core.legacy.data;

import top.mcmtr.core.data.Position;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.tool.EnumHelper;
import top.mcmtr.legacy.data.DataFixer;
import top.mcmtr.core.legacy.generated.data.CatenaryNodeConnectionSchema;

public final class CatenaryNodeConnection extends CatenaryNodeConnectionSchema {
    public CatenaryNodeConnection(ReaderBase readerBase) {
        super(readerBase);
        updateData(readerBase);
    }

    public Position getEndPoint() {
        return DataFixer.fromLong(catenaryNodePos);
    }

    public long getEndPointLong() {
        return catenaryNodePos;
    }

    public CatenaryType getCatenaryType() {
        return EnumHelper.valueOf(CatenaryType.CATENARY, catenaryType);
    }

    public enum CatenaryType {
        CATENARY(),
        ELECTRIC(),
        RIGID_CATENARY(),
        RIGID_SOFT_CATENARY(),
        TRANS_CATENARY(),
        TRANS_ELECTRIC();

        CatenaryType() {
        }
    }
}
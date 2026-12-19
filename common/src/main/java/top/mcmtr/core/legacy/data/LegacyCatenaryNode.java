package top.mcmtr.core.legacy.data;

import top.mcmtr.core.data.Position;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.legacy.data.DataFixer;
import top.mcmtr.core.legacy.generated.data.CatenaryNodeSchema;

import java.util.function.Consumer;

public final class LegacyCatenaryNode extends CatenaryNodeSchema {
    public LegacyCatenaryNode(ReaderBase readerBase) {
        super(readerBase);
        updateData(readerBase);
    }

    @Override
    public String getHexId() {
        return Utilities.numberToPaddedHexString(catenaryNodePos);
    }

    @Override
    public boolean isValid() {
        return true;
    }

    public Position getStartPosition() {
        return DataFixer.fromLong(catenaryNodePos);
    }

    public long getStartPositionLong() {
        return catenaryNodePos;
    }

    public void iterateConnections(Consumer<CatenaryNodeConnection> consumer) {
        catenaryConnections.forEach(consumer);
    }
}
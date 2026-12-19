package top.mcmtr.core.legacy.data;

import top.mcmtr.core.data.Position;
import top.mcmtr.core.serializer.ReaderBase;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.legacy.data.DataFixer;
import top.mcmtr.core.legacy.generated.data.RigidCatenaryNodeSchema;

import java.util.function.Consumer;

public final class LegacyRigidCatenaryNode extends RigidCatenaryNodeSchema {
    public LegacyRigidCatenaryNode(ReaderBase readerBase) {
        super(readerBase);
        updateData(readerBase);
    }

    @Override
    public String getHexId() {
        return Utilities.numberToPaddedHexString(rigidCatenaryNodePos);
    }

    @Override
    public boolean isValid() {
        return true;
    }

    public Position getStartPosition() {
        return DataFixer.fromLong(rigidCatenaryNodePos);
    }

    public long getStartPositionLong() {
        return rigidCatenaryNodePos;
    }

    public void iterateConnections(Consumer<RigidCatenaryNodeConnection> consumer) {
        rigidCatenaryNodeConnections.forEach(consumer);
    }
}
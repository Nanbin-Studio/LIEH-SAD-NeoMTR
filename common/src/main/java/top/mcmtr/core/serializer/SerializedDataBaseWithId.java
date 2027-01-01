package top.mcmtr.core.serializer;

public interface SerializedDataBaseWithId extends SerializedDataBase {

	String getHexId();

	boolean isValid();
}

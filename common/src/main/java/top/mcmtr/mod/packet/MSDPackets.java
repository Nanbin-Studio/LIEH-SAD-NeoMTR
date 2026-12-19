package top.mcmtr.mod.packet;

public class MSDPackets {

	public static void register() {
		MSDNetworking.registerPacket(MSDPacketDeleteData.class, MSDPacketDeleteData::new);
		MSDNetworking.registerPacket(MSDPacketRequestData.class, MSDPacketRequestData::new);
		MSDNetworking.registerPacket(MSDPacketUpdateData.class, MSDPacketUpdateData::new);
		MSDNetworking.registerPacket(MSDPacketResetData.class, MSDPacketResetData::new);
		MSDNetworking.registerPacket(MSDPacketOpenCatenaryScreen.class, MSDPacketOpenCatenaryScreen::new);
		MSDNetworking.registerPacket(MSDPacketUpdateCatenaryNode.class, MSDPacketUpdateCatenaryNode::new);
		MSDNetworking.registerPacket(MSDPacketUpdateYamanoteRailwaySignConfig.class, MSDPacketUpdateYamanoteRailwaySignConfig::new);
		MSDNetworking.registerPacket(MSDPacketOpenBlockEntityScreen.class, MSDPacketOpenBlockEntityScreen::new);
		MSDNetworking.registerPacket(MSDPacketOpenCustomScreen.class, MSDPacketOpenCustomScreen::new);
		MSDNetworking.registerPacket(MSDPacketUpdateCustomText.class, MSDPacketUpdateCustomText::new);
		MSDNetworking.registerPacket(MSDPacketUpdateModel.class, MSDPacketUpdateModel::new);
		MSDNetworking.registerPacket(MSDPacketOpenCatenaryWithModelScreen.class, MSDPacketOpenCatenaryWithModelScreen::new);
	}
}

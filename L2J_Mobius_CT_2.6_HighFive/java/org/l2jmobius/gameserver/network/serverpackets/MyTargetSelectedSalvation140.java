package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class MyTargetSelectedSalvation140 implements IClientOutgoingPacket
{
	private final int _objectId;
	private final int _color;

	public MyTargetSelectedSalvation140(MyTargetSelected src)
	{
		_objectId = src.getObjectId();
		_color = src.getColor();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.MY_TARGET_SELECTED.writeId(packet);
		packet.writeD(0x01); // Grand Crusade
		packet.writeD(_objectId);
		packet.writeH(_color);
		packet.writeD(0x00);
		return true;
	}
}

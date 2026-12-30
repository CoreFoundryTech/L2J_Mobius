package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class TeleportToLocationSalvation140 implements IClientOutgoingPacket
{
	private final int _targetObjId;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _heading;

	public TeleportToLocationSalvation140(TeleportToLocation src)
	{
		_targetObjId = src.getTargetObjId();
		_x = src.getX();
		_y = src.getY();
		_z = src.getZ();
		_heading = src.getHeading();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.TELEPORT_TO_LOCATION.writeId(packet);
		packet.writeD(_targetObjId);
		packet.writeD(_x);
		packet.writeD(_y);
		packet.writeD(_z);
		packet.writeD(0x00);
		packet.writeD(_heading);
		packet.writeD(0x00); // Salvation 140 trailing field
		return true;
	}
}

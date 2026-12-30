package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class StatusUpdateSalvation140 implements IClientOutgoingPacket
{
	private final StatusUpdate _src;

	public StatusUpdateSalvation140(StatusUpdate src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final List<StatusUpdate.Attribute> attrs = _src.getAttributes();
		OutgoingPackets.STATUS_UPDATE.writeId(packet);
		packet.writeD(_src.getObjectId());
		packet.writeD(0x00); // casterObjId
		packet.writeC(0x00); // isVisible
		packet.writeC(attrs.size());
		for (StatusUpdate.Attribute a : attrs)
		{
			packet.writeC(a.id);
			packet.writeD(a.value);
		}
		return true;
	}
}

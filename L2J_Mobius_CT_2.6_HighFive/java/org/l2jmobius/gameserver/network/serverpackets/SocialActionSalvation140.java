package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class SocialActionSalvation140 implements IClientOutgoingPacket
{
	private final SocialAction _src;

	public SocialActionSalvation140(SocialAction src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.SOCIAL_ACTION.writeId(packet);
		packet.writeD(_src.getObjectId());
		packet.writeD(_src.getActionId());
		packet.writeD(0x00);
		return true;
	}
}

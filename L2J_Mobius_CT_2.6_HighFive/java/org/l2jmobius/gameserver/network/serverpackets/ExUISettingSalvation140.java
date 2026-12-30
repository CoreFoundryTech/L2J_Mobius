package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class ExUISettingSalvation140 implements IClientOutgoingPacket
{
	public static final ExUISettingSalvation140 STATIC_PACKET = new ExUISettingSalvation140();

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x71);
		packet.writeD(0);
		return true;
	}
}

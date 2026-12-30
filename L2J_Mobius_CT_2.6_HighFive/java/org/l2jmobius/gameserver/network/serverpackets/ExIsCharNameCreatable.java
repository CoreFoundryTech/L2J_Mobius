package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class ExIsCharNameCreatable implements IClientOutgoingPacket
{
	private final int _allowed;

	public ExIsCharNameCreatable(int allowed)
	{
		_allowed = allowed;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x10B);
		packet.writeD(_allowed);
		return true;
	}
}

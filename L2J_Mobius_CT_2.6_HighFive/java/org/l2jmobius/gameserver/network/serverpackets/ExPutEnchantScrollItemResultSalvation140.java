package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class ExPutEnchantScrollItemResultSalvation140 implements IClientOutgoingPacket
{
	private final int _result;

	public ExPutEnchantScrollItemResultSalvation140(int result)
	{
		_result = result;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x152);
		packet.writeD(_result);
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class ExRemoveEnchantSupportItemResultSalvation140 implements IClientOutgoingPacket
{
	public static final ExRemoveEnchantSupportItemResultSalvation140 STATIC_PACKET = new ExRemoveEnchantSupportItemResultSalvation140();

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x153);
		return true;
	}
}

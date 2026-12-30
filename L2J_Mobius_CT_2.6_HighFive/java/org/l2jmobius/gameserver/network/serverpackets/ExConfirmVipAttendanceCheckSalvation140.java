package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class ExConfirmVipAttendanceCheckSalvation140 implements IClientOutgoingPacket
{
	private final boolean _available;
	private final int _index;

	public ExConfirmVipAttendanceCheckSalvation140(boolean available, int index)
	{
		_available = available;
		_index = index;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x17F);
		packet.writeC(_available ? 0x01 : 0x00);
		packet.writeC(_index);
		packet.writeD(0x00);
		packet.writeD(0x00);
		return true;
	}
}

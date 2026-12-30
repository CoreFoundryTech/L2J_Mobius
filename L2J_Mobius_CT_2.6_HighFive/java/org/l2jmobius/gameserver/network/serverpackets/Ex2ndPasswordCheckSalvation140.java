package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;

public class Ex2ndPasswordCheckSalvation140 implements IClientOutgoingPacket
{
	public static final int PASSWORD_NEW = 0x00;
	public static final int PASSWORD_PROMPT = 0x01;
	public static final int PASSWORD_OK = 0x02;

	private final int _windowType;

	public Ex2ndPasswordCheckSalvation140(int windowType)
	{
		_windowType = windowType;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x105);
		packet.writeD(_windowType);
		packet.writeD(0x00);
		return true;
	}
}

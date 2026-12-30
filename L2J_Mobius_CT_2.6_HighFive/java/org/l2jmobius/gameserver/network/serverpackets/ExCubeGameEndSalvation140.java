package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExCubeGameEndSalvation140 implements IClientOutgoingPacket
{
	private final boolean _isRedTeamWin;

	public ExCubeGameEndSalvation140(ExCubeGameEnd src)
	{
		boolean win = false;
		try { Field f = ExCubeGameEnd.class.getDeclaredField("_isRedTeamWin"); f.setAccessible(true); win = f.getBoolean(src); } catch (Exception e) {}
		_isRedTeamWin = win;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x99);
		packet.writeD(0x01);
		packet.writeD(_isRedTeamWin ? 0x01 : 0x00);
		packet.writeD(0x00);
		return true;
	}
}

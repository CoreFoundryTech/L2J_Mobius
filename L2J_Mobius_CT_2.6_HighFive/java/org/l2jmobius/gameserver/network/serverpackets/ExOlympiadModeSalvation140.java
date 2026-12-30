package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExOlympiadModeSalvation140 implements IClientOutgoingPacket
{
	private final int _mode;

	public ExOlympiadModeSalvation140(ExOlympiadMode src)
	{
		int m = 0;
		try { Field f = ExOlympiadMode.class.getDeclaredField("_mode"); f.setAccessible(true); m = f.getInt(src); } catch (Exception e) {}
		_mode = m;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x7D);
		packet.writeC(_mode);
		return true;
	}
}

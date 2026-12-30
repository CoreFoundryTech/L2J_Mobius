package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExRotationSalvation140 implements IClientOutgoingPacket
{
	private final int _charId;
	private final int _heading;

	public ExRotationSalvation140(ExRotation src)
	{
		int cid = 0;
		int hdg = 0;
		try
		{
			Field f1 = ExRotation.class.getDeclaredField("_charId");
			f1.setAccessible(true);
			cid = f1.getInt(src);
			Field f2 = ExRotation.class.getDeclaredField("_heading");
			f2.setAccessible(true);
			hdg = f2.getInt(src);
		}
		catch (Exception e) {}
		_charId = cid;
		_heading = hdg;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xC2);
		packet.writeD(_charId);
		packet.writeD(_heading);
		return true;
	}
}

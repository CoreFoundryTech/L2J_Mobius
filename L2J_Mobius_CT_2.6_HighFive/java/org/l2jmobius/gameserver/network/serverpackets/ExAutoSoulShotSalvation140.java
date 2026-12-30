package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ExAutoSoulShotSalvation140 implements IClientOutgoingPacket
{
	private final int _itemId;
	private final int _enable;

	public ExAutoSoulShotSalvation140(ExAutoSoulShot src)
	{
		int id = 0, en = 0;
		try
		{
			Field f1 = ExAutoSoulShot.class.getDeclaredField("_itemId"); f1.setAccessible(true); id = f1.getInt(src);
			Field f2 = ExAutoSoulShot.class.getDeclaredField("_type"); f2.setAccessible(true); en = f2.getInt(src);
		}
		catch (Exception e) {}
		_itemId = id; _enable = en;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.EX_AUTO_SOULSHOT.writeId(packet);
		packet.writeD(_itemId);
		packet.writeD(_enable);
		packet.writeD(0); // 0 = soulshot/spiritshot default slot
		return true;
	}
}

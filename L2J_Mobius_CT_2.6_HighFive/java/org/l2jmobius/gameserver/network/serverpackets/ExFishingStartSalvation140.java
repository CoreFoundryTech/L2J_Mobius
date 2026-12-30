package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Creature;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ExFishingStartSalvation140 implements IClientOutgoingPacket
{
	private final Creature _creature;
	private final int _fishType, _x, _y, _z;
	private final boolean _isNightLure;

	public ExFishingStartSalvation140(ExFishingStart src)
	{
		Creature c = null; int ft = 0, x = 0, y = 0, z = 0; boolean nl = false;
		try
		{
			Field f1 = ExFishingStart.class.getDeclaredField("_creature"); f1.setAccessible(true); c = (Creature) f1.get(src);
			Field f2 = ExFishingStart.class.getDeclaredField("_fishType"); f2.setAccessible(true); ft = f2.getInt(src);
			Field f3 = ExFishingStart.class.getDeclaredField("_x"); f3.setAccessible(true); x = f3.getInt(src);
			Field f4 = ExFishingStart.class.getDeclaredField("_y"); f4.setAccessible(true); y = f4.getInt(src);
			Field f5 = ExFishingStart.class.getDeclaredField("_z"); f5.setAccessible(true); z = f5.getInt(src);
			Field f6 = ExFishingStart.class.getDeclaredField("_isNightLure"); f6.setAccessible(true); nl = f6.getBoolean(src);
		}
		catch (Exception e) {}
		_creature = c; _fishType = ft; _x = x; _y = y; _z = z; _isNightLure = nl;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_creature == null) return false;
		OutgoingPackets.EX_FISHING_START.writeId(packet);
		packet.writeD(_creature.getObjectId());
		packet.writeC(_fishType);
		packet.writeD(_x);
		packet.writeD(_y);
		packet.writeD(_z);
		packet.writeC(_isNightLure ? 0x02 : 0x01);
		return true;
	}
}

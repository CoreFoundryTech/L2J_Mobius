package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class AcquireSkillInfoSalvation140 implements IClientOutgoingPacket
{
	private final int _id, _level, _spCost;
	private final List<?> _reqs;

	public AcquireSkillInfoSalvation140(AcquireSkillInfo src)
	{
		int id = 0, lvl = 1, sp = 0; List<?> reqs = Collections.emptyList();
		try
		{
			Field f1 = AcquireSkillInfo.class.getDeclaredField("_id"); f1.setAccessible(true); id = f1.getInt(src);
			Field f2 = AcquireSkillInfo.class.getDeclaredField("_level"); f2.setAccessible(true); lvl = f2.getInt(src);
			Field f3 = AcquireSkillInfo.class.getDeclaredField("_spCost"); f3.setAccessible(true); sp = f3.getInt(src);
			Field f4 = AcquireSkillInfo.class.getDeclaredField("_reqs"); f4.setAccessible(true); List<?> t = (List<?>) f4.get(src); if (t != null) reqs = t;
		}
		catch (Exception e) {}
		_id = id; _level = lvl; _spCost = sp; _reqs = reqs;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ACQUIRE_SKILL_INFO.writeId(packet);
		packet.writeD(_id);
		packet.writeD(_level);
		packet.writeQ(_spCost);
		packet.writeD(0); // mode
		packet.writeD(_reqs.size());
		for (Object req : _reqs)
		{
			try
			{
				Class<?> c = req.getClass();
				packet.writeD(c.getField("type").getInt(req));
				packet.writeD(c.getField("itemId").getInt(req));
				packet.writeQ(c.getField("count").getInt(req));
				packet.writeD(c.getField("unk").getInt(req));
			}
			catch (Exception e) {}
		}
		return true;
	}
}

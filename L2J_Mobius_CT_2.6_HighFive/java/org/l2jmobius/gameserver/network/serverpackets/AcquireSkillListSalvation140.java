package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class AcquireSkillListSalvation140 implements IClientOutgoingPacket
{
	private final List<?> _skills;

	public AcquireSkillListSalvation140(AcquireSkillList src)
	{
		List<?> list = Collections.emptyList();
		try
		{
			Field f = AcquireSkillList.class.getDeclaredField("_skills");
			f.setAccessible(true);
			List<?> tmp = (List<?>) f.get(src);
			if (tmp != null) list = tmp;
		}
		catch (Exception e) {}
		_skills = list;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ACQUIRE_SKILL_LIST.writeId(packet);
		packet.writeH(_skills.size());
		for (Object sk : _skills)
		{
			try
			{
				Class<?> c = sk.getClass();
				int id = c.getField("id").getInt(sk);
				int nextLvl = c.getField("nextLevel").getInt(sk);
				int spCost = c.getField("spCost").getInt(sk);
				packet.writeD(id);
				packet.writeD(nextLvl);
				packet.writeQ(spCost);
				packet.writeC(1); // min level
				packet.writeH(0); // dual class level
				packet.writeC(0); // required items count
				packet.writeC(0); // remove skills count
			}
			catch (Exception e) {}
		}
		return true;
	}
}

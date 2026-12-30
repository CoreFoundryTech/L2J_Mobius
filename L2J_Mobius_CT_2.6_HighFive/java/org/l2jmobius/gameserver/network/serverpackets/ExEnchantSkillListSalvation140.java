package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ExEnchantSkillListSalvation140 implements IClientOutgoingPacket
{
	private final int _typeOrd;
	private final List<?> _skills;

	public ExEnchantSkillListSalvation140(ExEnchantSkillList src)
	{
		int ord = 0; List<?> sk = Collections.emptyList();
		try
		{
			Field f1 = ExEnchantSkillList.class.getDeclaredField("_type"); f1.setAccessible(true); Enum<?> e = (Enum<?>) f1.get(src); if (e != null) ord = e.ordinal();
			Field f2 = ExEnchantSkillList.class.getDeclaredField("_skills"); f2.setAccessible(true); List<?> t = (List<?>) f2.get(src); if (t != null) sk = t;
		}
		catch (Exception e) {}
		_typeOrd = ord; _skills = sk;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.EX_ENCHANT_SKILL_LIST.writeId(packet);
		packet.writeD(_typeOrd);
		packet.writeD(_skills.size());
		for (Object s : _skills)
		{
			try
			{
				Class<?> c = s.getClass();
				packet.writeD(c.getField("id").getInt(s));
				int lvl = c.getField("nextLevel").getInt(s);
				packet.writeH(lvl % 100);
				packet.writeH(lvl >= 100 ? (lvl / 100) * 1000 + (lvl % 100) : 0);
			}
			catch (Exception e) {}
		}
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ExEnchantSkillInfoSalvation140 implements IClientOutgoingPacket
{
	private final int _id, _lvl;
	private final boolean _maxEnchanted;
	private final List<Integer> _routes;

	@SuppressWarnings("unchecked")
	public ExEnchantSkillInfoSalvation140(ExEnchantSkillInfo src)
	{
		int id = 0, lvl = 1; boolean max = false; List<Integer> routes = Collections.emptyList();
		try
		{
			Field f1 = ExEnchantSkillInfo.class.getDeclaredField("_id"); f1.setAccessible(true); id = f1.getInt(src);
			Field f2 = ExEnchantSkillInfo.class.getDeclaredField("_lvl"); f2.setAccessible(true); lvl = f2.getInt(src);
			Field f3 = ExEnchantSkillInfo.class.getDeclaredField("_maxEnchanted"); f3.setAccessible(true); max = f3.getBoolean(src);
			Field f4 = ExEnchantSkillInfo.class.getDeclaredField("_routes"); f4.setAccessible(true); List<Integer> t = (List<Integer>) f4.get(src); if (t != null) routes = t;
		}
		catch (Exception e) {}
		_id = id; _lvl = lvl; _maxEnchanted = max; _routes = routes;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.EX_ENCHANT_SKILL_INFO.writeId(packet);
		packet.writeD(_id);
		packet.writeH(_lvl % 100);
		packet.writeH(_lvl >= 100 ? (_lvl / 100) * 1000 + (_lvl % 100) : 0);
		packet.writeD(_maxEnchanted ? 0 : 1);
		packet.writeD(_lvl > 100 ? 1 : 0);
		packet.writeD(_routes.size());
		for (int r : _routes)
		{
			packet.writeH(r % 100);
			packet.writeH(r >= 100 ? (r / 100) * 1000 + (r % 100) : 0);
		}
		return true;
	}
}

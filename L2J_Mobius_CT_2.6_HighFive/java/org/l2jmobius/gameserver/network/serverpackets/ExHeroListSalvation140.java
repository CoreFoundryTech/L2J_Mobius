package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.StatsSet;
import org.l2jmobius.gameserver.model.entity.Hero;
import org.l2jmobius.gameserver.model.olympiad.Olympiad;

public class ExHeroListSalvation140 implements IClientOutgoingPacket
{
	private final Map<Integer, StatsSet> _heroList;

	@SuppressWarnings("unchecked")
	public ExHeroListSalvation140(ExHeroList src)
	{
		Map<Integer, StatsSet> m = Collections.emptyMap();
		try { Field f = ExHeroList.class.getDeclaredField("_heroList"); f.setAccessible(true); Map<Integer, StatsSet> t = (Map<Integer, StatsSet>) f.get(src); if (t != null) m = t; } catch (Exception e) {}
		_heroList = m;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x7A);
		packet.writeD(_heroList.size());
		for (StatsSet hero : _heroList.values())
		{
			packet.writeS(hero.getString(Olympiad.CHAR_NAME, ""));
			packet.writeD(hero.getInt(Olympiad.CLASS_ID, 0));
			packet.writeS(hero.getString(Hero.CLAN_NAME, ""));
			packet.writeD(hero.getInt(Hero.CLAN_CREST, 0));
			packet.writeS(hero.getString(Hero.ALLY_NAME, ""));
			packet.writeD(hero.getInt(Hero.ALLY_CREST, 0));
			packet.writeD(hero.getInt(Hero.COUNT, 0));
			packet.writeD(0x00);
		}
		return true;
	}
}

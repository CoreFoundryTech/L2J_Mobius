package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Creature;
import org.l2jmobius.gameserver.model.skills.BuffInfo;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PartySpelledSalvation140 implements IClientOutgoingPacket
{
	private final Creature _creature;
	private final List<BuffInfo> _effects;

	@SuppressWarnings("unchecked")
	public PartySpelledSalvation140(PartySpelled src)
	{
		Creature c = null;
		List<BuffInfo> eff = Collections.emptyList();
		try
		{
			Field f1 = PartySpelled.class.getDeclaredField("_creature");
			f1.setAccessible(true);
			c = (Creature) f1.get(src);
			Field f2 = PartySpelled.class.getDeclaredField("_effects");
			f2.setAccessible(true);
			eff = (List<BuffInfo>) f2.get(src);
		}
		catch (Exception e) {}
		_creature = c;
		_effects = eff;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_creature == null) return false;
		OutgoingPackets.PARTY_SPELLED.writeId(packet);
		packet.writeD(_creature.isServitor() ? 2 : _creature.isPet() ? 1 : 0);
		packet.writeD(_creature.getObjectId());
		int count = 0;
		for (BuffInfo info : _effects)
		{
			if ((info != null) && info.isInUse()) count++;
		}
		packet.writeD(count);
		for (BuffInfo info : _effects)
		{
			if ((info != null) && info.isInUse())
			{
				packet.writeD(info.getSkill().getDisplayId());
				packet.writeH(info.getSkill().getDisplayLevel());
				packet.writeH(0x00);
				packet.writeD(info.getSkill().getAbnormalType().ordinal());
				final int time = info.getTime();
				if (time >= Short.MAX_VALUE)
				{
					packet.writeH(Short.MAX_VALUE);
					packet.writeD(time);
				}
				else
				{
					packet.writeH(time);
				}
			}
		}
		return true;
	}
}

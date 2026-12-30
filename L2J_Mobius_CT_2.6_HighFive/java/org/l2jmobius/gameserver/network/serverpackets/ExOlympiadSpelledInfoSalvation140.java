package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.skills.BuffInfo;

public class ExOlympiadSpelledInfoSalvation140 implements IClientOutgoingPacket
{
	private final int _playerId;
	private final List<BuffInfo> _effects;

	@SuppressWarnings("unchecked")
	public ExOlympiadSpelledInfoSalvation140(ExOlympiadSpelledInfo src)
	{
		int pid = 0;
		List<BuffInfo> eff = Collections.emptyList();
		try
		{
			Field f1 = ExOlympiadSpelledInfo.class.getDeclaredField("_playerId"); f1.setAccessible(true); pid = f1.getInt(src);
			Field f2 = ExOlympiadSpelledInfo.class.getDeclaredField("_effects"); f2.setAccessible(true); eff = (List<BuffInfo>) f2.get(src);
		}
		catch (Exception e) {}
		_playerId = pid; _effects = eff;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x7C);
		packet.writeD(_playerId);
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

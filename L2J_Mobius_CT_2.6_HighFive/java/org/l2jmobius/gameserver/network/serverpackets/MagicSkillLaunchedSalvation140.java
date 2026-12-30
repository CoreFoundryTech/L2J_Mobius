package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.WorldObject;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class MagicSkillLaunchedSalvation140 implements IClientOutgoingPacket
{
	private final MagicSkillLaunched _src;

	public MagicSkillLaunchedSalvation140(MagicSkillLaunched src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final List<WorldObject> targets = _src.getTargets();
		OutgoingPackets.MAGIC_SKILL_LAUNCHED.writeId(packet);
		packet.writeD(0x00); // castingType NORMAL
		packet.writeD(_src.getObjectId());
		packet.writeD(_src.getSkillId());
		packet.writeD(_src.getSkillLevel());
		packet.writeD(targets.size());
		for (WorldObject target : targets)
		{
			packet.writeD(target.getObjectId());
		}
		return true;
	}
}

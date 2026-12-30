package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Location;
import org.l2jmobius.gameserver.model.actor.Creature;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class MagicSkillUseSalvation140 implements IClientOutgoingPacket
{
	private final MagicSkillUse _src;

	public MagicSkillUseSalvation140(MagicSkillUse src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final Creature c = _src.getCreature();
		final Creature t = _src.getTarget();
		final List<Location> gl = _src.getGroundLocations();

		OutgoingPackets.MAGIC_SKILL_USE.writeId(packet);
		packet.writeD(0x00); // castingType NORMAL
		packet.writeD(c.getObjectId());
		packet.writeD(t.getObjectId());
		packet.writeD(_src.getSkillId());
		packet.writeD(_src.getSkillLevel());
		packet.writeD(_src.getHitTime());
		packet.writeD(-1); // reuseGroup
		packet.writeD(_src.getReuseDelay());
		packet.writeD(c.getX());
		packet.writeD(c.getY());
		packet.writeD(c.getZ());
		packet.writeH(0x00); // unknown list
		packet.writeH(gl != null ? gl.size() : 0);
		if (gl != null)
		{
			for (Location loc : gl)
			{
				packet.writeD(loc.getX());
				packet.writeD(loc.getY());
				packet.writeD(loc.getZ());
			}
		}
		packet.writeD(t.getX());
		packet.writeD(t.getY());
		packet.writeD(t.getZ());
		packet.writeD(0x00); // actionId flag
		packet.writeD(0x00); // actionId
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Iterator;
import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Hit;
import org.l2jmobius.gameserver.model.Location;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class AttackSalvation140 implements IClientOutgoingPacket
{
	private final Attack _src;

	public AttackSalvation140(Attack src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final List<Hit> hits = _src.getHits();
		if (hits.isEmpty())
		{
			return false;
		}
		final Iterator<Hit> it = hits.iterator();
		final Hit first = it.next();
		final Location aLoc = _src.getAttackerLoc();
		final Location tLoc = _src.getTargetLoc();
		final int grade = _src.getSsGrade();

		OutgoingPackets.ATTACK.writeId(packet);
		packet.writeD(_src.getAttackerObjId());
		packet.writeD(first.getTargetId());
		packet.writeD(0x00); // Ertheia unknown
		packet.writeD(first.getDamage());
		packet.writeD(first.getFlags());
		packet.writeD(grade);
		packet.writeD(aLoc.getX());
		packet.writeD(aLoc.getY());
		packet.writeD(aLoc.getZ());
		packet.writeH(hits.size() - 1);
		while (it.hasNext())
		{
			final Hit h = it.next();
			packet.writeD(h.getTargetId());
			packet.writeD(h.getDamage());
			packet.writeD(h.getFlags());
			packet.writeD(grade);
		}
		packet.writeD(tLoc.getX());
		packet.writeD(tLoc.getY());
		packet.writeD(tLoc.getZ());
		return true;
	}
}

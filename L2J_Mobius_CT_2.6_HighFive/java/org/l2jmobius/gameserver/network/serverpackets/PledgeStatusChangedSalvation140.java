package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeStatusChangedSalvation140 implements IClientOutgoingPacket
{
	private final Clan _clan;

	public PledgeStatusChangedSalvation140(PledgeStatusChanged src)
	{
		Clan c = null;
		try { Field f = PledgeStatusChanged.class.getDeclaredField("_clan"); f.setAccessible(true); c = (Clan) f.get(src); } catch (Exception e) {}
		_clan = c;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_clan == null) return false;
		OutgoingPackets.PLEDGE_STATUS_CHANGED.writeId(packet);
		packet.writeD(0x00);
		packet.writeD(_clan.getLeaderId());
		packet.writeD(_clan.getId());
		packet.writeD(_clan.getCrestId());
		packet.writeD(_clan.getAllyId());
		packet.writeD(_clan.getAllyCrestId());
		packet.writeD(_clan.getCrestLargeId());
		packet.writeD(0x00);
		return true;
	}
}

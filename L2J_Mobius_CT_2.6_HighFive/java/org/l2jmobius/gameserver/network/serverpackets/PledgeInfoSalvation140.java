package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeInfoSalvation140 implements IClientOutgoingPacket
{
	private final Clan _clan;

	public PledgeInfoSalvation140(PledgeInfo src)
	{
		Clan c = null;
		try { Field f = PledgeInfo.class.getDeclaredField("_clan"); f.setAccessible(true); c = (Clan) f.get(src); } catch (Exception e) {}
		_clan = c;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_clan == null) return false;
		OutgoingPackets.PLEDGE_INFO.writeId(packet);
		packet.writeD(Config.SERVER_ID);
		packet.writeD(_clan.getId());
		packet.writeS(_clan.getName());
		packet.writeS(_clan.getAllyName() != null ? _clan.getAllyName() : "");
		return true;
	}
}

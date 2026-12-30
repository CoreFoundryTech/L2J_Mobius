package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeShowInfoUpdateSalvation140 implements IClientOutgoingPacket
{
	private final Clan _clan;

	public PledgeShowInfoUpdateSalvation140(PledgeShowInfoUpdate src)
	{
		Clan c = null;
		try { Field f = PledgeShowInfoUpdate.class.getDeclaredField("_clan"); f.setAccessible(true); c = (Clan) f.get(src); } catch (Exception e) {}
		_clan = c;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_clan == null) return false;
		OutgoingPackets.PLEDGE_SHOW_INFO_UPDATE.writeId(packet);
		packet.writeD(_clan.getId());
		packet.writeD(Config.SERVER_ID);
		packet.writeD(_clan.getCrestId());
		packet.writeD(_clan.getLevel());
		packet.writeD(_clan.getCastleId());
		packet.writeD(0x00);
		packet.writeD(_clan.getHideoutId());
		packet.writeD(_clan.getFortId());
		packet.writeD(_clan.getRank());
		packet.writeD(_clan.getReputationScore());
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(_clan.getAllyId());
		packet.writeS(_clan.getAllyName() != null ? _clan.getAllyName() : "");
		packet.writeD(_clan.getAllyCrestId());
		packet.writeD(_clan.isAtWar() ? 1 : 0);
		packet.writeD(0x00);
		packet.writeD(0x00);
		return true;
	}
}

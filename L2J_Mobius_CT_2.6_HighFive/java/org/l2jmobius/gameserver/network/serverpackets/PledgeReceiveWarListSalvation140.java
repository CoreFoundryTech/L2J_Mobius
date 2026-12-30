package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collection;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.data.sql.impl.ClanTable;
import org.l2jmobius.gameserver.model.clan.Clan;

public class PledgeReceiveWarListSalvation140 implements IClientOutgoingPacket
{
	private final Clan _clan;
	private final int _tab;

	public PledgeReceiveWarListSalvation140(PledgeReceiveWarList src)
	{
		Clan c = null; int tab = 0;
		try
		{
			Field f1 = PledgeReceiveWarList.class.getDeclaredField("_clan"); f1.setAccessible(true); c = (Clan) f1.get(src);
			Field f2 = PledgeReceiveWarList.class.getDeclaredField("_tab"); f2.setAccessible(true); tab = f2.getInt(src);
		}
		catch (Exception e) {}
		_clan = c; _tab = tab;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_clan == null) return false;
		packet.writeC(0xFE);
		packet.writeH(0x40);
		packet.writeD(_tab);
		final Collection<Integer> wars = (_tab == 0) ? _clan.getWarList() : _clan.getAttackerList();
		packet.writeD(wars.size());
		for (int id : wars)
		{
			final Clan opp = ClanTable.getInstance().getClan(id);
			if (opp == null) continue;
			packet.writeS(opp.getName());
			packet.writeD(2); // IN_WAR
			packet.writeD(0);
			packet.writeD(0);
			packet.writeD(0);
			packet.writeD(0);
		}
		return true;
	}
}

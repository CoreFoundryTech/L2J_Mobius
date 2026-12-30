package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.data.sql.impl.ClanTable;
import org.l2jmobius.gameserver.instancemanager.CastleManager;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.model.entity.Castle;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ExShowCastleInfoSalvation140 implements IClientOutgoingPacket
{
	public static final ExShowCastleInfoSalvation140 STATIC_PACKET = new ExShowCastleInfoSalvation140();

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.EX_SHOW_CASTLE_INFO.writeId(packet);
		final List<Castle> castles = CastleManager.getInstance().getCastles();
		packet.writeD(castles.size());
		for (Castle castle : castles)
		{
			packet.writeD(castle.getResidenceId());
			if (castle.getOwnerId() > 0)
			{
				final Clan owner = ClanTable.getInstance().getClan(castle.getOwnerId());
				packet.writeS(owner != null ? owner.getName() : "");
			}
			else
			{
				packet.writeS("");
			}
			packet.writeD(castle.getTaxPercent());
			packet.writeD((int) (castle.getSiege().getSiegeDate().getTimeInMillis() / 1000));
			packet.writeC(castle.getSiege().isInProgress() ? 0x01 : 0x00);
			packet.writeC(0x00); // castle side
		}
		return true;
	}
}

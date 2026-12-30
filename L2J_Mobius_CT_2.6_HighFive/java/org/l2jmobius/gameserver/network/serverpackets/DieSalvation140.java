package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class DieSalvation140 implements IClientOutgoingPacket
{
	private final Die _src;

	public DieSalvation140(Die src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final Clan clan = _src.getClan();
		OutgoingPackets.DIE.writeId(packet);
		packet.writeD(_src.getObjectId());
		packet.writeD(_src.canTeleport() ? 0x01 : 0x00);
		packet.writeD((clan != null) && (clan.getHideoutId() > 0) ? 0x01 : 0x00);
		packet.writeD((clan != null) && (clan.getCastleId() > 0) ? 0x01 : 0x00);
		packet.writeD(0x00); // outpost
		packet.writeD(_src.isSweepable() ? 0x01 : 0x00);
		packet.writeD(_src.isStaticRes() ? 0x01 : 0x00);
		packet.writeD((clan != null) && (clan.getFortId() > 0) ? 0x01 : 0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeC(0x00); // hideAnimation
		packet.writeD(0x00); // itemsEnabled
		packet.writeD(0x00); // items size
		return true;
	}
}

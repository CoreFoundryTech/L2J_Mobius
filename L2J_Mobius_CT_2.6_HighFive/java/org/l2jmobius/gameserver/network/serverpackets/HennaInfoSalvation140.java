package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.Henna;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class HennaInfoSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final List<Henna> _hennas = new ArrayList<>();

	public HennaInfoSalvation140(PlayerInstance player)
	{
		_player = player;
		for (int i = 1; i <= 3; i++)
		{
			final Henna h = player.getHenna(i);
			if (h != null)
			{
				_hennas.add(h);
			}
		}
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.HENNA_INFO.writeId(packet);
		packet.writeH(_player.getHennaStatINT());
		packet.writeH(_player.getHennaStatSTR());
		packet.writeH(_player.getHennaStatCON());
		packet.writeH(_player.getHennaStatMEN());
		packet.writeH(_player.getHennaStatDEX());
		packet.writeH(_player.getHennaStatWIT());
		packet.writeH(0); // LUC
		packet.writeH(0); // CHA
		packet.writeD(3 - _player.getHennaEmptySlots());
		packet.writeD(_hennas.size());
		for (Henna henna : _hennas)
		{
			packet.writeD(henna.getDyeId());
			packet.writeD(henna.isAllowedClass(_player.getClassId()) ? 0x01 : 0x00);
		}
		packet.writeD(0);
		packet.writeD(0);
		packet.writeD(0);
		return true;
	}
}

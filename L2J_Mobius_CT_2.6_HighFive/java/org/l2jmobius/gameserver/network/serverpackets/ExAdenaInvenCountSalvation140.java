package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class ExAdenaInvenCountSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;

	public ExAdenaInvenCountSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x13E);
		packet.writeQ(_player.getAdena());
		packet.writeH(_player.getInventory().getSize());
		return true;
	}
}

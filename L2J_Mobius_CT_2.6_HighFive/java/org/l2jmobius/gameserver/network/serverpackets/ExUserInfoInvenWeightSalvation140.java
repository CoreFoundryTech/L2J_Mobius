package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class ExUserInfoInvenWeightSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;

	public ExUserInfoInvenWeightSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x166);
		packet.writeD(_player.getObjectId());
		packet.writeD(_player.getCurrentLoad());
		packet.writeD(_player.getMaxLoad());
		return true;
	}
}

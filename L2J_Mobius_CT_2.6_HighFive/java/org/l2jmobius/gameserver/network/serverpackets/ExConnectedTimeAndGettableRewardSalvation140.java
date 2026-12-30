package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.instancemanager.DailyMissionSalvation140Manager;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class ExConnectedTimeAndGettableRewardSalvation140 implements IClientOutgoingPacket
{
	private final int _availableCount;

	public ExConnectedTimeAndGettableRewardSalvation140(PlayerInstance player)
	{
		_availableCount = DailyMissionSalvation140Manager.getInstance().getAvailableCount(player);
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x1A9);
		packet.writeD(0x00);
		packet.writeD(_availableCount);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		return true;
	}
}

package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.instancemanager.DailyMissionSalvation140Manager;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.ExConnectedTimeAndGettableRewardSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOneDayReceiveRewardListSalvation140;

public class RequestOneDayRewardReceiveSalvation140 implements IClientIncomingPacket
{
	private int _id;

	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		_id = packet.readH();
		return true;
	}

	@Override
	public void run(GameClient client)
	{
		final PlayerInstance player = client.getPlayer();
		if (player == null)
		{
			return;
		}
		DailyMissionSalvation140Manager.getInstance().claimReward(player, _id);
		player.sendPacket(new ExOneDayReceiveRewardListSalvation140(player, true));
		player.sendPacket(new ExConnectedTimeAndGettableRewardSalvation140(player));
	}
}

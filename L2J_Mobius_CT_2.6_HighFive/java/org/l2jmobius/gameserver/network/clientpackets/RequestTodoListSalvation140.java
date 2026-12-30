package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.ExConnectedTimeAndGettableRewardSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOneDayReceiveRewardListSalvation140;

public class RequestTodoListSalvation140 implements IClientIncomingPacket
{
	private int _tab;
	@SuppressWarnings("unused")
	private boolean _showAllLevels;

	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		_tab = packet.readC();
		_showAllLevels = packet.readC() == 1;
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
		if (_tab == 9)
		{
			player.sendPacket(new ExOneDayReceiveRewardListSalvation140(player, true));
			player.sendPacket(new ExConnectedTimeAndGettableRewardSalvation140(player));
		}
	}
}

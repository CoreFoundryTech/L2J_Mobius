package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.ExRemoveEnchantSupportItemResultSalvation140;

public class RequestExRemoveEnchantSupportItemSalvation140 implements IClientIncomingPacket
{
	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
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
		player.setActiveEnchantSupportItemId(PlayerInstance.ID_NONE);
		player.sendPacket(ExRemoveEnchantSupportItemResultSalvation140.STATIC_PACKET);
	}
}

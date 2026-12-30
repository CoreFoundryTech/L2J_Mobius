package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.instancemanager.AttendanceSalvation140Manager;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.ExConfirmVipAttendanceCheckSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExVipAttendanceItemListSalvation140;

public class RequestVipAttendanceCheckSalvation140 implements IClientIncomingPacket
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
		final int claimedIndex = AttendanceSalvation140Manager.getInstance().claimToday(player);
		if (claimedIndex > 0)
		{
			player.sendPacket(new ExConfirmVipAttendanceCheckSalvation140(true, claimedIndex));
			player.sendPacket(new ExVipAttendanceItemListSalvation140(player));
		}
	}
}

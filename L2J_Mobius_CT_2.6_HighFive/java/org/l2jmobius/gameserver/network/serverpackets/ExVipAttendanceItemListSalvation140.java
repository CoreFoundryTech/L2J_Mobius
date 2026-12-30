package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.instancemanager.AttendanceSalvation140Manager;
import org.l2jmobius.gameserver.instancemanager.AttendanceSalvation140Manager.AttendanceState;
import org.l2jmobius.gameserver.instancemanager.AttendanceSalvation140Manager.RewardItem;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class ExVipAttendanceItemListSalvation140 implements IClientOutgoingPacket
{
	private final boolean _available;
	private final int _index;

	public ExVipAttendanceItemListSalvation140(PlayerInstance player)
	{
		final AttendanceState st = AttendanceSalvation140Manager.getInstance().getState(player);
		_available = st.isRewardAvailable();
		_index = st.getEffectiveIndex();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x17E);
		packet.writeC(_available ? (_index + 1) : _index);
		packet.writeC(_index);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeC(0x01);
		packet.writeC(_available ? 0x01 : 0x00);
		packet.writeC(250);
		final List<RewardItem> rewards = AttendanceSalvation140Manager.getInstance().getRewards();
		packet.writeC(rewards.size());
		int counter = 0;
		for (RewardItem reward : rewards)
		{
			counter++;
			packet.writeD(reward.itemId);
			packet.writeQ(reward.count);
			packet.writeC(0x01);
			packet.writeC(((counter % 7) == 0) ? 0x01 : 0x00);
		}
		packet.writeC(0x00);
		packet.writeD(0x00);
		return true;
	}
}

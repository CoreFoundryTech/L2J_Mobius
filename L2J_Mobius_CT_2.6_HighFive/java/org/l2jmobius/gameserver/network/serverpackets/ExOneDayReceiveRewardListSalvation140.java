package org.l2jmobius.gameserver.network.serverpackets;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.instancemanager.DailyMissionSalvation140Manager;
import org.l2jmobius.gameserver.instancemanager.DailyMissionSalvation140Manager.MissionEntry;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class ExOneDayReceiveRewardListSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final List<MissionEntry> _rewards;
	private final int _dayRemainTime;
	private final int _weekRemainTime;
	private final int _monthRemainTime;

	public ExOneDayReceiveRewardListSalvation140(PlayerInstance player, boolean sendRewards)
	{
		_player = player;
		_rewards = sendRewards ? DailyMissionSalvation140Manager.getInstance().getMissions(player) : Collections.emptyList();
		final LocalDateTime now = LocalDateTime.now();
		final ZoneId zone = ZoneId.systemDefault();
		final long nowSec = now.atZone(zone).toEpochSecond();

		LocalDateTime nextDay = now.withHour(6).withMinute(30).withSecond(0).withNano(0);
		if (!nextDay.isAfter(now))
		{
			nextDay = nextDay.plusDays(1);
		}
		LocalDateTime nextWeek = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY)).withHour(6).withMinute(30).withSecond(0).withNano(0);
		if (!nextWeek.isAfter(now))
		{
			nextWeek = nextWeek.plusWeeks(1);
		}
		LocalDateTime nextMonth = now.withDayOfMonth(1).withHour(6).withMinute(30).withSecond(0).withNano(0);
		if (!nextMonth.isAfter(now))
		{
			nextMonth = nextMonth.plusMonths(1);
		}

		_dayRemainTime = (int) Math.max(0, nextDay.atZone(zone).toEpochSecond() - nowSec);
		_weekRemainTime = (int) Math.max(0, nextWeek.atZone(zone).toEpochSecond() - nowSec);
		_monthRemainTime = (int) Math.max(0, nextMonth.atZone(zone).toEpochSecond() - nowSec);
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x1A8);
		packet.writeD(_dayRemainTime);
		packet.writeD(_weekRemainTime);
		packet.writeD(_monthRemainTime);
		packet.writeC(0x17);
		packet.writeD(_player.getClassId().getId());
		packet.writeD(LocalDate.now().getDayOfWeek().ordinal());
		packet.writeD(_rewards.size());
		for (MissionEntry entry : _rewards)
		{
			packet.writeH(entry.id);
			packet.writeC(entry.status);
			packet.writeC(entry.required > 1 ? 0x01 : 0x00);
			packet.writeD(entry.progress);
			packet.writeD(entry.required);
		}
		return true;
	}
}

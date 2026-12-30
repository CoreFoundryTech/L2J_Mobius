package org.l2jmobius.gameserver.instancemanager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class DailyMissionSalvation140Manager
{
	private static final Logger LOGGER = Logger.getLogger(DailyMissionSalvation140Manager.class.getName());

	public static final int STATUS_AVAILABLE = 1;
	public static final int STATUS_NOT_AVAILABLE = 2;
	public static final int STATUS_COMPLETED = 3;

	public static final int MISSION_WEEKEND_LOGIN = 224;
	public static final int MISSION_MONTHLY_LOGIN = 225;
	public static final int MISSION_JOIN_CLAN = 232;

	public static class MissionEntry
	{
		public final int id;
		public final int status;
		public final int progress;
		public final int required;

		public MissionEntry(int id, int status, int progress, int required)
		{
			this.id = id;
			this.status = status;
			this.progress = progress;
			this.required = required;
		}
	}

	private final Map<Integer, Map<Integer, Long>> _claimedCache = new ConcurrentHashMap<>();

	private DailyMissionSalvation140Manager()
	{
	}

	private Map<Integer, Long> getClaimedMap(int charId)
	{
		return _claimedCache.computeIfAbsent(charId, id ->
		{
			final Map<Integer, Long> map = new ConcurrentHashMap<>();
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT rewardId, lastCompleted FROM character_daily_rewards WHERE charId = ?"))
			{
				ps.setInt(1, id);
				try (ResultSet rs = ps.executeQuery())
				{
					while (rs.next())
					{
						map.put(rs.getInt("rewardId"), rs.getLong("lastCompleted"));
					}
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "DailyMissionSalvation140Manager: failed to load claimed rewards for charId=" + id, e);
			}
			return map;
		});
	}

	private boolean isClaimed(PlayerInstance player, int missionId)
	{
		final Long last = getClaimedMap(player.getObjectId()).get(missionId);
		if (last == null)
		{
			return false;
		}
		if (missionId == MISSION_WEEKEND_LOGIN)
		{
			final LocalDate lastDate = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(last), ZoneId.systemDefault()).toLocalDate();
			final LocalDate thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			return !lastDate.isBefore(thisMonday);
		}
		if (missionId == MISSION_MONTHLY_LOGIN)
		{
			final LocalDate lastDate = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(last), ZoneId.systemDefault()).toLocalDate();
			final LocalDate now = LocalDate.now();
			return (lastDate.getYear() == now.getYear()) && (lastDate.getMonth() == now.getMonth());
		}
		return true;
	}

	private void markClaimed(PlayerInstance player, int missionId)
	{
		final long now = System.currentTimeMillis();
		getClaimedMap(player.getObjectId()).put(missionId, now);
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO character_daily_rewards (charId, rewardId, status, progress, lastCompleted) VALUES (?, ?, 3, 1, ?)"))
		{
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, missionId);
			ps.setLong(3, now);
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "DailyMissionSalvation140Manager: failed to save rewardId=" + missionId + " for " + player.getName(), e);
		}
	}

	public List<MissionEntry> getMissions(PlayerInstance player)
	{
		final List<MissionEntry> list = new ArrayList<>(84);
		final int level = player.getLevel();

		// Level missions: Lv. 2 (id=24) through Lv. 80 (id=102)
		for (int reqLevel = 2; reqLevel <= 80; reqLevel++)
		{
			final int missionId = reqLevel + 22;
			final int status;
			if (isClaimed(player, missionId))
			{
				status = STATUS_COMPLETED;
			}
			else if (level >= reqLevel)
			{
				status = STATUS_AVAILABLE;
			}
			else
			{
				status = STATUS_NOT_AVAILABLE;
			}
			list.add(new MissionEntry(missionId, status, Math.min(level, reqLevel), reqLevel));
		}

		// Weekend Login (id=224)
		final DayOfWeek dow = LocalDate.now().getDayOfWeek();
		final boolean isWeekend = (dow == DayOfWeek.SATURDAY) || (dow == DayOfWeek.SUNDAY);
		if (isClaimed(player, MISSION_WEEKEND_LOGIN))
		{
			list.add(new MissionEntry(MISSION_WEEKEND_LOGIN, STATUS_COMPLETED, 1, 1));
		}
		else
		{
			list.add(new MissionEntry(MISSION_WEEKEND_LOGIN, isWeekend ? STATUS_AVAILABLE : STATUS_NOT_AVAILABLE, isWeekend ? 1 : 0, 1));
		}

		// Monthly Login (id=225)
		if (isClaimed(player, MISSION_MONTHLY_LOGIN))
		{
			list.add(new MissionEntry(MISSION_MONTHLY_LOGIN, STATUS_COMPLETED, 1, 1));
		}
		else
		{
			list.add(new MissionEntry(MISSION_MONTHLY_LOGIN, STATUS_AVAILABLE, 1, 1));
		}

		// Join the Clan (id=232)
		final boolean hasClan = player.getClan() != null;
		if (isClaimed(player, MISSION_JOIN_CLAN))
		{
			list.add(new MissionEntry(MISSION_JOIN_CLAN, STATUS_COMPLETED, 1, 1));
		}
		else
		{
			list.add(new MissionEntry(MISSION_JOIN_CLAN, hasClan ? STATUS_AVAILABLE : STATUS_NOT_AVAILABLE, hasClan ? 1 : 0, 1));
		}

		return list;
	}

	public int getAvailableCount(PlayerInstance player)
	{
		int count = 0;
		for (MissionEntry entry : getMissions(player))
		{
			if (entry.status == STATUS_AVAILABLE)
			{
				count++;
			}
		}
		return count;
	}

	public synchronized boolean claimReward(PlayerInstance player, int missionId)
	{
		if (isClaimed(player, missionId))
		{
			return false;
		}

		if ((missionId >= 24) && (missionId <= 102))
		{
			final int reqLevel = missionId - 22;
			if (player.getLevel() < reqLevel)
			{
				return false;
			}
			markClaimed(player, missionId);
			giveLevelReward(player, reqLevel);
			return true;
		}
		else if (missionId == MISSION_WEEKEND_LOGIN)
		{
			final DayOfWeek dow = LocalDate.now().getDayOfWeek();
			if ((dow != DayOfWeek.SATURDAY) && (dow != DayOfWeek.SUNDAY))
			{
				return false;
			}
			markClaimed(player, missionId);
			player.addAdena("DailyMission", 5_000_000L, player, true);
			player.addItem("DailyMission", 6577, 2, player, true);
			player.addItem("DailyMission", 6622, 2, player, true);
			return true;
		}
		else if (missionId == MISSION_MONTHLY_LOGIN)
		{
			markClaimed(player, missionId);
			player.addAdena("DailyMission", 15_000_000L, player, true);
			player.addItem("DailyMission", 6577, 3, player, true);
			player.addItem("DailyMission", 6578, 3, player, true);
			player.addItem("DailyMission", 6622, 5, player, true);
			return true;
		}
		else if (missionId == MISSION_JOIN_CLAN)
		{
			if (player.getClan() == null)
			{
				return false;
			}
			markClaimed(player, missionId);
			player.addAdena("DailyMission", 3_000_000L, player, true);
			player.addItem("DailyMission", 6577, 1, player, true);
			player.addItem("DailyMission", 6622, 2, player, true);
			return true;
		}
		return false;
	}

	private void giveLevelReward(PlayerInstance player, int reqLevel)
	{
		if (reqLevel <= 19)
		{
			player.addAdena("DailyMission", reqLevel * 50_000L, player, true);
			final int ssId = (reqLevel < 10) ? 1835 : 1463;
			final int bssId = (reqLevel < 10) ? 3947 : 3948;
			player.addItem("DailyMission", ssId, 500, player, true);
			player.addItem("DailyMission", bssId, 500, player, true);
			if ((reqLevel == 10) || (reqLevel == 18))
			{
				player.addItem("DailyMission", 955, 2, player, true);
				player.addItem("DailyMission", 956, 3, player, true);
			}
		}
		else if (reqLevel <= 39)
		{
			player.addAdena("DailyMission", reqLevel * 100_000L, player, true);
			player.addItem("DailyMission", 1463, 1000, player, true);
			player.addItem("DailyMission", 3948, 1000, player, true);
			if ((reqLevel % 5) == 0)
			{
				player.addItem("DailyMission", 955, 3, player, true);
				player.addItem("DailyMission", 956, 5, player, true);
			}
		}
		else if (reqLevel <= 51)
		{
			player.addAdena("DailyMission", reqLevel * 200_000L, player, true);
			player.addItem("DailyMission", 1464, 1500, player, true);
			player.addItem("DailyMission", 3949, 1500, player, true);
			if ((reqLevel == 40) || (reqLevel == 45) || (reqLevel == 50))
			{
				player.addItem("DailyMission", 951, 3, player, true);
				player.addItem("DailyMission", 952, 5, player, true);
			}
		}
		else if (reqLevel <= 60)
		{
			player.addAdena("DailyMission", reqLevel * 350_000L, player, true);
			player.addItem("DailyMission", 1465, 2000, player, true);
			player.addItem("DailyMission", 3950, 2000, player, true);
			if ((reqLevel == 52) || (reqLevel == 55) || (reqLevel == 60))
			{
				player.addItem("DailyMission", 947, 3, player, true);
				player.addItem("DailyMission", 948, 5, player, true);
			}
		}
		else if (reqLevel <= 75)
		{
			player.addAdena("DailyMission", reqLevel * 500_000L, player, true);
			player.addItem("DailyMission", 1466, 2500, player, true);
			player.addItem("DailyMission", 3951, 2500, player, true);
			if ((reqLevel == 61) || (reqLevel == 65) || (reqLevel == 70) || (reqLevel == 75))
			{
				player.addItem("DailyMission", 729, 3, player, true);
				player.addItem("DailyMission", 730, 5, player, true);
				player.addItem("DailyMission", 6622, 2, player, true);
			}
		}
		else
		{
			player.addAdena("DailyMission", reqLevel * 1_000_000L, player, true);
			player.addItem("DailyMission", 1467, 3000, player, true);
			player.addItem("DailyMission", 3952, 3000, player, true);
			player.addItem("DailyMission", 6577, 2, player, true);
			player.addItem("DailyMission", 6578, 3, player, true);
			player.addItem("DailyMission", 6622, 5, player, true);
			final int[] stones = { 9546, 9547, 9548, 9549, 9551 };
			player.addItem("DailyMission", stones[(reqLevel - 76) % stones.length], 10, player, true);
		}
	}

	public static DailyMissionSalvation140Manager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder
	{
		protected static final DailyMissionSalvation140Manager INSTANCE = new DailyMissionSalvation140Manager();
	}
}

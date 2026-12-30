package org.l2jmobius.gameserver.instancemanager;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class AttendanceSalvation140Manager
{
	private static final Logger LOGGER = Logger.getLogger(AttendanceSalvation140Manager.class.getName());

	public static class RewardItem
	{
		public final int itemId;
		public final long count;

		public RewardItem(int itemId, long count)
		{
			this.itemId = itemId;
			this.count = count;
		}
	}

	public static class AttendanceState
	{
		public int rewardIndex; // 0..28
		public LocalDate lastRewardDate;

		public AttendanceState(int rewardIndex, LocalDate lastRewardDate)
		{
			this.rewardIndex = rewardIndex;
			this.lastRewardDate = lastRewardDate;
		}

		public boolean isRewardAvailable()
		{
			return (lastRewardDate == null) || lastRewardDate.isBefore(LocalDate.now());
		}

		public int getEffectiveIndex()
		{
			if (isRewardAvailable() && (rewardIndex >= 28))
			{
				return 0;
			}
			return rewardIndex;
		}
	}

	private final List<RewardItem> _rewards;
	private final Map<String, AttendanceState> _cache = new ConcurrentHashMap<>();

	private AttendanceSalvation140Manager()
	{
		final List<RewardItem> r = new ArrayList<>(28);
		// Week 1
		r.add(new RewardItem(57, 1_000_000L));   // Day 1: 1M Adena
		r.add(new RewardItem(1467, 2000L));      // Day 2: 2000 Soulshot S
		r.add(new RewardItem(3952, 2000L));      // Day 3: 2000 Blessed Spiritshot S
		r.add(new RewardItem(5592, 50L));        // Day 4: 50 Greater CP Potion
		r.add(new RewardItem(6622, 3L));         // Day 5: 3 Giant's Codex
		r.add(new RewardItem(9546, 5L));         // Day 6: 5 Fire Stone
		r.add(new RewardItem(6577, 2L));         // Day 7: 2 Blessed EWS
		// Week 2
		r.add(new RewardItem(57, 2_500_000L));   // Day 8: 2.5M Adena
		r.add(new RewardItem(9547, 5L));         // Day 9: 5 Water Stone
		r.add(new RewardItem(9548, 5L));         // Day 10: 5 Wind Stone
		r.add(new RewardItem(9549, 5L));         // Day 11: 5 Earth Stone
		r.add(new RewardItem(9551, 5L));         // Day 12: 5 Holy Stone
		r.add(new RewardItem(9550, 5L));         // Day 13: 5 Dark Stone
		r.add(new RewardItem(6578, 3L));         // Day 14: 3 Blessed EAS
		// Week 3
		r.add(new RewardItem(57, 5_000_000L));   // Day 15: 5M Adena
		r.add(new RewardItem(6622, 5L));         // Day 16: 5 Giant's Codex
		r.add(new RewardItem(9627, 3L));         // Day 17: 3 Giant's Codex - Mastery
		r.add(new RewardItem(8762, 2L));         // Day 18: 2 Top-Grade Life Stone 76
		r.add(new RewardItem(9576, 2L));         // Day 19: 2 Top-Grade Life Stone 80
		r.add(new RewardItem(5592, 100L));       // Day 20: 100 Greater CP Potion
		r.add(new RewardItem(6577, 3L));         // Day 21: 3 Blessed EWS
		// Week 4
		r.add(new RewardItem(57, 10_000_000L));  // Day 22: 10M Adena
		r.add(new RewardItem(9552, 5L));         // Day 23: 5 Fire Crystal
		r.add(new RewardItem(9553, 5L));         // Day 24: 5 Water Crystal
		r.add(new RewardItem(9554, 5L));         // Day 25: 5 Wind Crystal
		r.add(new RewardItem(9555, 5L));         // Day 26: 5 Earth Crystal
		r.add(new RewardItem(9627, 5L));         // Day 27: 5 Giant's Codex - Mastery
		r.add(new RewardItem(6577, 5L));         // Day 28: 5 Blessed EWS
		_rewards = Collections.unmodifiableList(r);
	}

	public List<RewardItem> getRewards()
	{
		return _rewards;
	}

	public AttendanceState getState(PlayerInstance player)
	{
		final String account = player.getAccountName();
		return _cache.computeIfAbsent(account, acc ->
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT rewardIndex, rewardDate FROM account_attendance_rewards WHERE accountName = ?"))
			{
				ps.setString(1, acc);
				try (ResultSet rs = ps.executeQuery())
				{
					if (rs.next())
					{
						final Date d = rs.getDate("rewardDate");
						return new AttendanceState(rs.getInt("rewardIndex"), d != null ? d.toLocalDate() : null);
					}
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "AttendanceSalvation140Manager: load failed for " + acc, e);
			}
			return new AttendanceState(0, null);
		});
	}

	public synchronized int claimToday(PlayerInstance player)
	{
		final AttendanceState st = getState(player);
		if (!st.isRewardAvailable())
		{
			return -1;
		}
		final int currentIndex = st.getEffectiveIndex(); // 0..27
		final int newIndex = currentIndex + 1;           // 1..28
		final RewardItem reward = _rewards.get(currentIndex);

		st.rewardIndex = newIndex;
		st.lastRewardDate = LocalDate.now();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO account_attendance_rewards (accountName, rewardIndex, rewardDate) VALUES (?, ?, ?)"))
		{
			ps.setString(1, player.getAccountName());
			ps.setInt(2, newIndex);
			ps.setDate(3, Date.valueOf(st.lastRewardDate));
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AttendanceSalvation140Manager: save failed for " + player.getAccountName(), e);
		}

		if (reward.itemId == 57)
		{
			player.addAdena("AttendanceReward", reward.count, player, true);
		}
		else
		{
			player.addItem("AttendanceReward", reward.itemId, reward.count, player, true);
		}
		player.sendMessage("Has recibido tu Recompensa Diaria del Día " + newIndex + "!");
		return newIndex;
	}

	public static AttendanceSalvation140Manager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder
	{
		protected static final AttendanceSalvation140Manager INSTANCE = new AttendanceSalvation140Manager();
	}
}

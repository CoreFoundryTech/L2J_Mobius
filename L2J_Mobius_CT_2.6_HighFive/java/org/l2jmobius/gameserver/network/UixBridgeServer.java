package org.l2jmobius.gameserver.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.impl.MultisellData;
import org.l2jmobius.gameserver.data.xml.impl.NpcData;
import org.l2jmobius.gameserver.data.xml.impl.SkillData;
import org.l2jmobius.gameserver.instancemanager.AttendanceSalvation140Manager;
import org.l2jmobius.gameserver.instancemanager.DailyMissionSalvation140Manager;
import org.l2jmobius.gameserver.instancemanager.GrandBossManager;
import org.l2jmobius.gameserver.instancemanager.RaidBossSpawnManager;
import org.l2jmobius.gameserver.model.StatsSet;
import org.l2jmobius.gameserver.model.World;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.model.itemcontainer.Inventory;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.model.skills.Skill;
import org.l2jmobius.gameserver.network.serverpackets.BuyList;
import org.l2jmobius.gameserver.network.serverpackets.ExBuySellList;
import org.l2jmobius.gameserver.network.serverpackets.ExConnectedTimeAndGettableRewardSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOneDayReceiveRewardListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExVipAttendanceItemListSalvation140;
import org.l2jmobius.gameserver.data.xml.impl.BuyListData;

public class UixBridgeServer
{
	private static final Logger LOGGER = Logger.getLogger(UixBridgeServer.class.getName());
	private static final int PORT = 8091;
	private static final long START_TIME = System.currentTimeMillis();

	private static final int[] GRAND_BOSS_IDS = { 29001, 29006, 29014, 29020, 29028, 29068, 29118, 29179, 29047 };
	private static final int[] KEY_RAID_IDS = { 25054, 25126, 25220, 25035, 25325, 25109, 25282, 25286, 25514, 25527, 25718, 25719, 25720, 25721, 25722, 25723, 25724 };

	private static final int[] FIGHTER_BUFFS = {
		1204, 1068, 1040, 1036, 1077, 1242, 1086, 1240, 1268, 1045, 1048, 1035, 1388, 1363,
		271, 274, 275, 264, 267, 268, 269, 304, 349, 364
	};
	private static final int[] MAGE_BUFFS = {
		1204, 1040, 1036, 1085, 1059, 1303, 1078, 1045, 1048, 1035, 1389, 1413,
		273, 276, 365, 264, 267, 268, 304, 349, 363
	};

	private static final Map<String, int[]> TELEPORTS = new LinkedHashMap<>();
	static
	{
		// Cities
		TELEPORTS.put("giran", new int[] { 83400, 147943, -3404 });
		TELEPORTS.put("aden", new int[] { 147450, 26741, -2204 });
		TELEPORTS.put("dion", new int[] { 15670, 142983, -2705 });
		TELEPORTS.put("dion_pvp", new int[] { 18752, 145410, -3128 });
		TELEPORTS.put("goddard", new int[] { 147928, -55273, -2734 });
		TELEPORTS.put("rune", new int[] { 43799, -47727, -798 });
		TELEPORTS.put("heine", new int[] { 111409, 219364, -3545 });
		TELEPORTS.put("oren", new int[] { 82956, 53162, -1495 });
		TELEPORTS.put("gludio", new int[] { -12672, 122776, -3116 });
		TELEPORTS.put("gludin", new int[] { -80826, 149775, -3043 });
		TELEPORTS.put("hunters", new int[] { 117110, 76883, -2695 });
		TELEPORTS.put("schuttgart", new int[] { 87386, -143246, -1293 });
		// Farm zones
		TELEPORTS.put("dragon_valley", new int[] { 73024, 118485, -3720 });
		TELEPORTS.put("dv_bridge", new int[] { 102836, 111136, -3696 });
		TELEPORTS.put("antharas_lair", new int[] { 131116, 114333, -3704 });
		TELEPORTS.put("giants_cave", new int[] { 183543, 47225, -4370 });
		TELEPORTS.put("forge_gods", new int[] { 169018, -116303, -2432 });
		TELEPORTS.put("monastery", new int[] { 106414, -87799, -2920 });
		TELEPORTS.put("primeval", new int[] { 10468, -24569, -3645 });
		TELEPORTS.put("imperial_tomb", new int[] { 186699, -75915, -2826 });
		TELEPORTS.put("stakato", new int[] { 88909, -45354, -2104 });
		TELEPORTS.put("ketra", new int[] { 146954, -67390, -3660 });
		TELEPORTS.put("varka", new int[] { 125740, -40864, -3736 });
		TELEPORTS.put("toi_1", new int[] { 114649, 11115, -5120 });
		TELEPORTS.put("coliseum", new int[] { 146440, 46723, -3432 });
	}

	private HttpServer _server;

	private UixBridgeServer()
	{
	}

	public void start()
	{
		try
		{
			_server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
			_server.createContext("/api/state", this::handleState);
			_server.createContext("/api/action", this::handleAction);
			_server.setExecutor(Executors.newFixedThreadPool(4));
			_server.start();
			LOGGER.info("UixBridgeServer: HTML5 UIX Bridge listening on 0.0.0.0:" + PORT);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "UixBridgeServer: failed to start on port " + PORT, e);
		}
	}

	private PlayerInstance resolvePlayer(HttpExchange ex, String requestedChar)
	{
		final String remoteIp = ex.getRemoteAddress().getAddress().getHostAddress();
		PlayerInstance fallback = null;
		for (PlayerInstance p : World.getInstance().getPlayers())
		{
			if ((p == null) || !p.isOnline() || (p.getClient() == null) || p.getClient().isDetached())
			{
				continue;
			}
			final String pIp = p.getClient().getConnectionAddress().getHostAddress();
			if (remoteIp.equals(pIp))
			{
				if ((requestedChar != null) && !requestedChar.isEmpty() && requestedChar.equalsIgnoreCase(p.getName()))
				{
					return p;
				}
				if (fallback == null)
				{
					fallback = p;
				}
			}
		}
		return fallback;
	}

	private static String esc(String s)
	{
		if (s == null) return "";
		return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
	}

	private void sendJson(HttpExchange ex, int code, String json) throws IOException
	{
		final byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
		ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
		ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
		ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
		ex.sendResponseHeaders(code, bytes.length);
		try (OutputStream os = ex.getResponseBody())
		{
			os.write(bytes);
		}
	}

	private void handleState(HttpExchange ex) throws IOException
	{
		try
		{
		if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod()))
		{
			sendJson(ex, 200, "{}");
			return;
		}
		String charParam = null;
		final String q = ex.getRequestURI().getQuery();
		if ((q != null) && q.contains("char="))
		{
			charParam = q.substring(q.indexOf("char=") + 5).split("&")[0];
		}

		final PlayerInstance p = resolvePlayer(ex, charParam);
		final StringBuilder sb = new StringBuilder(4096);
		sb.append("{");
		sb.append("\"server\":{");
		sb.append("\"name\":\"Chile #1\",");
		sb.append("\"online\":").append(World.getInstance().getPlayers().size()).append(",");
		sb.append("\"uptimeSec\":").append((System.currentTimeMillis() - START_TIME) / 1000L);
		sb.append("},");

		if (p != null)
		{
			final int availMissions = DailyMissionSalvation140Manager.getInstance().getAvailableCount(p);
			final AttendanceSalvation140Manager.AttendanceState att = AttendanceSalvation140Manager.getInstance().getState(p);
			sb.append("\"player\":{");
			sb.append("\"online\":true,");
			sb.append("\"name\":\"").append(esc(p.getName())).append("\",");
			sb.append("\"level\":").append(p.getLevel()).append(",");
			sb.append("\"className\":\"").append(esc(p.getClassId().name().replace('_', ' '))).append("\",");
			sb.append("\"race\":\"").append(esc(p.getRace().name())).append("\",");
			sb.append("\"clan\":\"").append(esc(p.getClan() != null ? p.getClan().getName() : "Sin Clan")).append("\",");
			sb.append("\"adena\":").append(p.getAdena()).append(",");
			sb.append("\"pvp\":").append(p.getPvpKills()).append(",");
			sb.append("\"pk\":").append(p.getPkKills()).append(",");
			sb.append("\"noble\":").append(p.isNoble()).append(",");
			sb.append("\"hero\":").append(p.isHero()).append(",");
			sb.append("\"hp\":").append((int) p.getCurrentHp()).append(",\"maxHp\":").append(p.getMaxHp()).append(",");
			sb.append("\"mp\":").append((int) p.getCurrentMp()).append(",\"maxMp\":").append(p.getMaxMp()).append(",");
			sb.append("\"cp\":").append((int) p.getCurrentCp()).append(",\"maxCp\":").append(p.getMaxCp()).append(",");
			sb.append("\"availableMissions\":").append(availMissions).append(",");
			sb.append("\"attendanceAvailable\":").append(att.isRewardAvailable()).append(",");
			sb.append("\"attendanceDay\":").append(att.getEffectiveIndex() + 1).append(",");
			sb.append("\"equipped\":[");
			final int[] slots = {
				Inventory.PAPERDOLL_RHAND, Inventory.PAPERDOLL_LHAND, Inventory.PAPERDOLL_HEAD,
				Inventory.PAPERDOLL_CHEST, Inventory.PAPERDOLL_LEGS, Inventory.PAPERDOLL_GLOVES,
				Inventory.PAPERDOLL_FEET, Inventory.PAPERDOLL_NECK, Inventory.PAPERDOLL_LEAR,
				Inventory.PAPERDOLL_REAR, Inventory.PAPERDOLL_LFINGER, Inventory.PAPERDOLL_RFINGER,
				Inventory.PAPERDOLL_CLOAK, Inventory.PAPERDOLL_BELT
			};
			boolean firstEq = true;
			for (int slot : slots)
			{
				final ItemInstance it = p.getInventory().getPaperdollItem(slot);
				if (it != null)
				{
					if (!firstEq) sb.append(",");
					firstEq = false;
					sb.append("{\"name\":\"").append(esc(it.getName())).append("\",\"enchant\":").append(it.getEnchantLevel()).append("}");
				}
			}
			sb.append("]},");
		}
		else
		{
			sb.append("\"player\":{\"online\":false},");
		}

		// Bosses
		sb.append("\"bosses\":[");
		boolean firstBoss = true;
		for (int id : GRAND_BOSS_IDS)
		{
			final NpcTemplate tpl = NpcData.getInstance().getTemplate(id);
			if (tpl == null) continue;
			long respawn = 0;
			boolean alive = true;
			try
			{
				final StatsSet info = GrandBossManager.getInstance().getStatsSet(id);
				if (info != null)
				{
					respawn = info.getLong("respawn_time", 0);
					final int st = GrandBossManager.getInstance().getBossStatus(id);
					alive = (st == 0) || (respawn <= System.currentTimeMillis());
				}
			}
			catch (Throwable ignored) {}
			if (!firstBoss) sb.append(",");
			firstBoss = false;
			sb.append("{\"id\":").append(id).append(",\"name\":\"").append(esc(tpl.getName())).append("\",\"level\":").append(tpl.getLevel())
				.append(",\"type\":\"Grand Boss\",\"alive\":").append(alive).append(",\"respawn\":").append(respawn).append("}");
		}
		for (int id : KEY_RAID_IDS)
		{
			final NpcTemplate tpl = NpcData.getInstance().getTemplate(id);
			if (tpl == null) continue;
			final RaidBossSpawnManager.StatusEnum st = RaidBossSpawnManager.getInstance().getRaidBossStatusId(id);
			final boolean alive = (st == RaidBossSpawnManager.StatusEnum.ALIVE);
			if (!firstBoss) sb.append(",");
			firstBoss = false;
			sb.append("{\"id\":").append(id).append(",\"name\":\"").append(esc(tpl.getName())).append("\",\"level\":").append(tpl.getLevel())
				.append(",\"type\":\"Raid Boss\",\"alive\":").append(alive).append(",\"respawn\":0}");
		}
		sb.append("],");

		// Rankings
		sb.append("\"rankings\":{");
		sb.append("\"pvp\":").append(queryTop("SELECT char_name, level, pvpkills FROM characters WHERE accesslevel=0 ORDER BY pvpkills DESC, level DESC LIMIT 10")).append(",");
		sb.append("\"pk\":").append(queryTop("SELECT char_name, level, pkkills FROM characters WHERE accesslevel=0 ORDER BY pkkills DESC, level DESC LIMIT 10")).append(",");
		sb.append("\"level\":").append(queryTop("SELECT char_name, level, pvpkills FROM characters ORDER BY level DESC, exp DESC LIMIT 10"));
		sb.append("}}");
		sendJson(ex, 200, sb.toString());
		}
		catch (Throwable t)
		{
			LOGGER.log(Level.WARNING, "UixBridgeServer: handleState error", t);
			sendJson(ex, 500, "{\"error\":\"" + esc(t.toString()) + "\"}");
		}
	}

	private String queryTop(String sql)
	{
		final StringBuilder sb = new StringBuilder("[");
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery())
		{
			boolean first = true;
			while (rs.next())
			{
				if (!first) sb.append(",");
				first = false;
				sb.append("{\"name\":\"").append(esc(rs.getString(1))).append("\",\"level\":").append(rs.getInt(2)).append(",\"val\":").append(rs.getInt(3)).append("}");
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "UixBridgeServer: ranking query failed", e);
		}
		sb.append("]");
		return sb.toString();
	}

	private static String jsonField(String body, String key)
	{
		final String needle = "\"" + key + "\"";
		final int idx = body.indexOf(needle);
		if (idx < 0) return "";
		int colon = body.indexOf(':', idx + needle.length());
		if (colon < 0) return "";
		int i = colon + 1;
		while ((i < body.length()) && Character.isWhitespace(body.charAt(i))) i++;
		if (i >= body.length()) return "";
		if (body.charAt(i) == '"')
		{
			int end = body.indexOf('"', i + 1);
			return end > i ? body.substring(i + 1, end) : "";
		}
		int end = i;
		while ((end < body.length()) && (body.charAt(end) != ',') && (body.charAt(end) != '}') && !Character.isWhitespace(body.charAt(end))) end++;
		return body.substring(i, end);
	}

	private void handleAction(HttpExchange ex) throws IOException
	{
		if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod()))
		{
			sendJson(ex, 200, "{}");
			return;
		}
		final String body;
		try (InputStream is = ex.getRequestBody())
		{
			body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
		}
		final String action = jsonField(body, "action");
		final String param = jsonField(body, "param");
		final PlayerInstance p = resolvePlayer(ex, jsonField(body, "char"));
		if (p == null)
		{
			sendJson(ex, 400, "{\"ok\":false,\"msg\":\"No hay personaje conectado desde esta PC.\"}");
			return;
		}

		try
		{
			switch (action)
			{
				case "multisell":
				{
					final int listId = Integer.parseInt(param);
					MultisellData.getInstance().separateAndSend(listId, p, null, false);
					sendJson(ex, 200, "{\"ok\":true,\"closeOverlay\":true,\"msg\":\"Tienda abierta\"}");
					return;
				}
				case "sell":
				{
					p.sendPacket(new BuyList(BuyListData.getInstance().getBuyList(423), p.getAdena(), 0));
					p.sendPacket(new ExBuySellList(p, false));
					sendJson(ex, 200, "{\"ok\":true,\"closeOverlay\":true,\"msg\":\"Ventana de venta abierta\"}");
					return;
				}
				case "heal":
				{
					if (p.isInCombat() || p.isDead())
					{
						sendJson(ex, 200, "{\"ok\":false,\"msg\":\"No puedes curarte en combate o muerto.\"}");
						return;
					}
					p.setCurrentHp(p.getMaxHp());
					p.setCurrentMp(p.getMaxMp());
					p.setCurrentCp(p.getMaxCp());
					p.broadcastStatusUpdate();
					sendJson(ex, 200, "{\"ok\":true,\"msg\":\"HP / MP / CP restaurados al 100%\"}");
					return;
				}
				case "buff":
				{
					if (p.isInCombat() || p.isDead())
					{
						sendJson(ex, 200, "{\"ok\":false,\"msg\":\"No puedes buffearte en combate o muerto.\"}");
						return;
					}
					if ("cancel".equalsIgnoreCase(param))
					{
						p.stopAllEffectsExceptThoseThatLastThroughDeath();
						sendJson(ex, 200, "{\"ok\":true,\"msg\":\"Buffs removidos\"}");
						return;
					}
					final int[] list = "mage".equalsIgnoreCase(param) ? MAGE_BUFFS : FIGHTER_BUFFS;
					for (int sid : list)
					{
						final int maxLv = SkillData.getInstance().getMaxLevel(sid);
						final Skill sk = SkillData.getInstance().getSkill(sid, maxLv);
						if (sk != null)
						{
							sk.applyEffects(p, p);
						}
					}
					p.setCurrentHp(p.getMaxHp());
					p.setCurrentMp(p.getMaxMp());
					p.setCurrentCp(p.getMaxCp());
					p.broadcastStatusUpdate();
					sendJson(ex, 200, "{\"ok\":true,\"msg\":\"Buffs " + esc(param) + " aplicados\"}");
					return;
				}
				case "teleport":
				{
					if (p.isInCombat() || p.isDead() || p.isInOlympiadMode())
					{
						sendJson(ex, 200, "{\"ok\":false,\"msg\":\"No puedes teletransportarte ahora.\"}");
						return;
					}
					final int[] loc = TELEPORTS.get(param);
					if (loc == null)
					{
						sendJson(ex, 200, "{\"ok\":false,\"msg\":\"Destino inválido\"}");
						return;
					}
					p.teleToLocation(loc[0], loc[1], loc[2]);
					sendJson(ex, 200, "{\"ok\":true,\"closeOverlay\":true,\"msg\":\"Teletransportando...\"}");
					return;
				}
				case "missions":
				{
					p.sendPacket(new ExOneDayReceiveRewardListSalvation140(p, true));
					p.sendPacket(new ExConnectedTimeAndGettableRewardSalvation140(p));
					sendJson(ex, 200, "{\"ok\":true,\"closeOverlay\":true,\"msg\":\"Misiones abiertas\"}");
					return;
				}
				case "attendance":
				{
					p.sendPacket(new ExVipAttendanceItemListSalvation140(p));
					sendJson(ex, 200, "{\"ok\":true,\"closeOverlay\":true,\"msg\":\"Recompensa diaria abierta\"}");
					return;
				}
				default:
				{
					sendJson(ex, 400, "{\"ok\":false,\"msg\":\"Acción desconocida\"}");
					return;
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "UixBridgeServer: action error " + action, e);
			sendJson(ex, 500, "{\"ok\":false,\"msg\":\"Error interno en servidor\"}");
		}
	}

	public static UixBridgeServer getInstance()
	{
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder
	{
		protected static final UixBridgeServer INSTANCE = new UixBridgeServer();
	}
}

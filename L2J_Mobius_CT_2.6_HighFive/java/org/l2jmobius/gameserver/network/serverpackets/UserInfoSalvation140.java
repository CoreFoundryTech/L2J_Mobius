package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.data.xml.impl.ExperienceData;
import org.l2jmobius.gameserver.instancemanager.CursedWeaponsManager;
import org.l2jmobius.gameserver.model.Elementals;
import org.l2jmobius.gameserver.model.Party;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.model.zone.ZoneId;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class UserInfoSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final int _relation;
	private final int _runSpd;
	private final int _walkSpd;
	private final int _swimRunSpd;
	private final int _swimWalkSpd;
	private final int _flyRunSpd;
	private final int _flyWalkSpd;
	private final double _moveMultiplier;
	private final String _name;
	private final String _title;

	public UserInfoSalvation140(PlayerInstance player)
	{
		_player = player;
		_relation = calculateRelation(player);
		_moveMultiplier = player.getMovementSpeedMultiplier();
		_runSpd = (int) Math.round(player.getRunSpeed() / _moveMultiplier);
		_walkSpd = (int) Math.round(player.getWalkSpeed() / _moveMultiplier);
		_swimRunSpd = (int) Math.round(player.getSwimRunSpeed() / _moveMultiplier);
		_swimWalkSpd = (int) Math.round(player.getSwimWalkSpeed() / _moveMultiplier);
		_flyRunSpd = player.isFlying() ? _runSpd : 0;
		_flyWalkSpd = player.isFlying() ? _walkSpd : 0;
		_name = player.getAppearance().getVisibleName() != null ? player.getAppearance().getVisibleName() : player.getName();
		String t = player.getTitle() != null ? player.getTitle() : "";
		if (player.isGM() && player.isInvisible())
		{
			t = "[Invisible]";
		}
		_title = t;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.USER_INFO.writeId(packet);

		final int nameBytes = _name.length() * 2;
		final int titleBytes = _title.length() * 2;
		// 5 (header+masks) + 4 + (16+n) + 18 + 14 + 38 + 4 + 15 + 6 + 56 + 14 + 18 + 18 + 18 + 18 + 5 + (32+t) + 22 + 15 + 11 + 4 + 10 + 9 + 9 = 361 + n + t
		final int initSize = 361 + nameBytes + titleBytes;

		packet.writeD(_player.getObjectId());
		packet.writeD(initSize);
		packet.writeH(24);
		packet.writeB(new byte[]
		{
			(byte) 0xFF,
			(byte) 0xFF,
			(byte) 0xFE
		});

		// 0x00 RELATION (4)
		packet.writeD(_relation);

		// 0x01 BASIC_INFO (16 + nameBytes)
		packet.writeH(16 + nameBytes);
		packet.writeString(_name);
		packet.writeC(_player.isGM() ? 0x01 : 0x00);
		packet.writeC(_player.getRace().ordinal());
		packet.writeC(_player.getAppearance().getSex() ? 0x01 : 0x00);
		packet.writeD(_player.getBaseClass());
		packet.writeD(_player.getClassId().getId());
		packet.writeC(_player.getLevel());

		// 0x02 BASE_STATS (18)
		packet.writeH(18);
		packet.writeH(_player.getSTR());
		packet.writeH(_player.getDEX());
		packet.writeH(_player.getCON());
		packet.writeH(_player.getINT());
		packet.writeH(_player.getWIT());
		packet.writeH(_player.getMEN());
		packet.writeH(0); // LUC
		packet.writeH(0); // CHA

		// 0x03 MAX_HPCPMP (14)
		packet.writeH(14);
		packet.writeD(_player.getMaxHp());
		packet.writeD(_player.getMaxMp());
		packet.writeD(_player.getMaxCp());

		// 0x04 CURRENT_HPMPCP_EXP_SP (38)
		packet.writeH(38);
		packet.writeD((int) Math.round(_player.getCurrentHp()));
		packet.writeD((int) Math.round(_player.getCurrentMp()));
		packet.writeD((int) Math.round(_player.getCurrentCp()));
		packet.writeQ(_player.getSp());
		packet.writeQ(_player.getExp());
		final long lvlExp = ExperienceData.getInstance().getExpForLevel(_player.getLevel());
		final long nextExp = ExperienceData.getInstance().getExpForLevel(_player.getLevel() + 1);
		final double expPct = nextExp > lvlExp ? (double) (_player.getExp() - lvlExp) / (nextExp - lvlExp) : 0.0;
		packet.writeF(expPct);

		// 0x05 ENCHANTLEVEL (4)
		packet.writeH(4);
		packet.writeC(_player.getEnchantEffect());
		packet.writeC(0);

		// 0x06 APPAREANCE (15)
		packet.writeH(15);
		packet.writeD(_player.getAppearance().getHairStyle());
		packet.writeD(_player.getAppearance().getHairColor());
		packet.writeD(_player.getAppearance().getFace());
		packet.writeC(0x01);

		// 0x07 STATUS (6)
		packet.writeH(6);
		packet.writeC(_player.getMountType().ordinal());
		packet.writeC(_player.getPrivateStoreType().getId());
		packet.writeC(_player.hasDwarvenCraft() ? 1 : 0);
		packet.writeC(0); // Ability points

		// 0x08 STATS (56)
		packet.writeH(56);
		packet.writeH(_player.getActiveWeaponItem() != null ? 40 : 20);
		packet.writeD((int) _player.getPAtk(null));
		packet.writeD((int) _player.getPAtkSpd());
		packet.writeD((int) _player.getPDef(null));
		packet.writeD(_player.getEvasionRate(null));
		packet.writeD(_player.getAccuracy());
		packet.writeD(_player.getCriticalHit(null, null));
		packet.writeD((int) _player.getMAtk(null, null));
		packet.writeD(_player.getMAtkSpd());
		packet.writeD((int) _player.getPAtkSpd());
		packet.writeD(_player.getEvasionRate(null)); // Magic evasion fallback
		packet.writeD((int) _player.getMDef(null, null));
		packet.writeD(_player.getAccuracy()); // Magic accuracy fallback
		packet.writeD(_player.getMCriticalHit(null, null));

		// 0x09 ELEMENTALS (14)
		packet.writeH(14);
		packet.writeH(_player.getDefenseElementValue(Elementals.FIRE));
		packet.writeH(_player.getDefenseElementValue(Elementals.WATER));
		packet.writeH(_player.getDefenseElementValue(Elementals.WIND));
		packet.writeH(_player.getDefenseElementValue(Elementals.EARTH));
		packet.writeH(_player.getDefenseElementValue(Elementals.HOLY));
		packet.writeH(_player.getDefenseElementValue(Elementals.DARK));

		// 0x0A POSITION (18)
		packet.writeH(18);
		packet.writeD(_player.getX());
		packet.writeD(_player.getY());
		packet.writeD(_player.getZ());
		packet.writeD(_player.isInVehicle() ? _player.getVehicle().getObjectId() : 0);

		// 0x0B SPEED (18)
		packet.writeH(18);
		packet.writeH(_runSpd);
		packet.writeH(_walkSpd);
		packet.writeH(_swimRunSpd);
		packet.writeH(_swimWalkSpd);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(_flyRunSpd);
		packet.writeH(_flyWalkSpd);

		// 0x0C MULTIPLIER (18)
		packet.writeH(18);
		packet.writeF(_moveMultiplier);
		packet.writeF(_player.getAttackSpeedMultiplier());

		// 0x0D COL_RADIUS_HEIGHT (18)
		packet.writeH(18);
		packet.writeF(_player.getCollisionRadius());
		packet.writeF(_player.getCollisionHeight());

		// 0x0E ATK_ELEMENTAL (5)
		packet.writeH(5);
		final byte attackAttribute = _player.getAttackElement();
		packet.writeC(attackAttribute);
		packet.writeH(_player.getAttackElementValue(attackAttribute));

		// 0x0F CLAN (32 + titleBytes)
		packet.writeH(32 + titleBytes);
		packet.writeString(_title);
		packet.writeH(_player.getPledgeType());
		packet.writeD(_player.getClanId());
		packet.writeD(_player.getClanCrestLargeId());
		packet.writeD(_player.getClanCrestId());
		packet.writeD(_player.getClanPrivileges().getBitmask());
		packet.writeC(_player.isClanLeader() ? 0x01 : 0x00);
		packet.writeD(_player.getAllyId());
		packet.writeD(_player.getAllyCrestId());
		packet.writeC(_player.isInPartyMatchRoom() ? 0x01 : 0x00);

		// 0x10 SOCIAL (22)
		packet.writeH(22);
		packet.writeC(_player.getPvpFlag());
		packet.writeD(_player.getKarma());
		packet.writeC(_player.isNoble() ? 1 : 0);
		packet.writeC(_player.isHero() || (_player.isGM() && Config.GM_HERO_AURA) ? 1 : 0);
		packet.writeC(_player.getPledgeClass());
		packet.writeD(_player.getPkKills());
		packet.writeD(_player.getPvpKills());
		packet.writeH(_player.getRecomLeft());
		packet.writeH(_player.getRecomHave());

		// 0x11 VITA_FAME (15)
		packet.writeH(15);
		packet.writeD(_player.getVitalityPoints() * 7);
		packet.writeC(0x00);
		packet.writeD(_player.getFame());
		packet.writeD(0);

		// 0x12 SLOTS (11)
		packet.writeH(11);
		packet.writeC(_player.getInventory().getTalismanSlots());
		packet.writeC(0);
		packet.writeC(_player.getTeam().getId());
		packet.writeC(0);
		packet.writeC(0);
		packet.writeC(0);
		packet.writeC(0);
		packet.writeC(0);
		packet.writeC(0);

		// 0x13 MOVEMENTS (4)
		packet.writeH(4);
		packet.writeC(_player.isInsideZone(ZoneId.WATER) ? 1 : _player.isFlyingMounted() ? 2 : 0);
		packet.writeC(_player.isRunning() ? 0x01 : 0x00);

		// 0x14 COLOR (10)
		packet.writeH(10);
		packet.writeD(_player.getAppearance().getNameColor());
		packet.writeD(_player.getAppearance().getTitleColor());

		// 0x15 INVENTORY_LIMIT (9)
		packet.writeH(9);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(_player.getInventoryLimit());
		packet.writeC(_player.isCursedWeaponEquipped() ? CursedWeaponsManager.getInstance().getLevel(_player.getCursedWeaponEquippedId()) : 0);

		// 0x16 TRUE_HERO (9)
		packet.writeH(9);
		packet.writeD(0);
		packet.writeH(0);
		packet.writeC(0);

		return true;
	}

	private int calculateRelation(PlayerInstance player)
	{
		int relation = 0;
		final Party party = player.getParty();
		final Clan clan = player.getClan();
		if (party != null)
		{
			relation |= 0x08;
			if (party.getLeader() == _player)
			{
				relation |= 0x10;
			}
		}
		if (clan != null)
		{
			relation |= 0x20;
			if (clan.getLeaderId() == player.getObjectId())
			{
				relation |= 0x40;
			}
		}
		if (player.isInSiege())
		{
			relation |= 0x80;
		}
		return relation;
	}
}

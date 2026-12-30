package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.instancemanager.CursedWeaponsManager;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.itemcontainer.Inventory;
import org.l2jmobius.gameserver.model.zone.ZoneId;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class CharInfoSalvation140 implements IClientOutgoingPacket
{
	private static final int[] PAPERDOLL = {
		Inventory.PAPERDOLL_UNDER, Inventory.PAPERDOLL_HEAD, Inventory.PAPERDOLL_RHAND,
		Inventory.PAPERDOLL_LHAND, Inventory.PAPERDOLL_GLOVES, Inventory.PAPERDOLL_CHEST,
		Inventory.PAPERDOLL_LEGS, Inventory.PAPERDOLL_FEET, Inventory.PAPERDOLL_CLOAK,
		Inventory.PAPERDOLL_RHAND, Inventory.PAPERDOLL_HAIR, Inventory.PAPERDOLL_HAIR2
	};

	private final PlayerInstance _player;

	public CharInfoSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final double moveMult = _player.getMovementSpeedMultiplier();
		final int runSpd = (int) Math.round(_player.getRunSpeed() / moveMult);
		final int walkSpd = (int) Math.round(_player.getWalkSpeed() / moveMult);
		final int swimRun = (int) Math.round(_player.getSwimRunSpeed() / moveMult);
		final int swimWalk = (int) Math.round(_player.getSwimWalkSpeed() / moveMult);
		final int flyRun = _player.isFlying() ? runSpd : 0;
		final int flyWalk = _player.isFlying() ? walkSpd : 0;

		OutgoingPackets.CHAR_INFO.writeId(packet);
		packet.writeC(0x00); // Grand Crusade
		packet.writeD(_player.getX());
		packet.writeD(_player.getY());
		packet.writeD(_player.getZ());
		packet.writeD(_player.getVehicle() != null ? _player.getVehicle().getObjectId() : 0);
		packet.writeD(_player.getObjectId());
		packet.writeS(_player.getAppearance().getVisibleName());
		packet.writeH(_player.getRace().ordinal());
		packet.writeC(_player.getAppearance().getSex() ? 0x01 : 0x00);
		packet.writeD(_player.getBaseClass());

		for (int slot : PAPERDOLL)
		{
			packet.writeD(_player.getInventory().getPaperdollItemDisplayId(slot));
		}
		// 3 augment slots * 2 ints (RHAND, LHAND, RHAND)
		for (int i = 0; i < 6; i++)
		{
			packet.writeD(0x00);
		}
		packet.writeC(0x00); // armor enchant
		// 9 visual slots
		for (int i = 0; i < 9; i++)
		{
			packet.writeD(0x00);
		}

		packet.writeC(_player.getPvpFlag());
		packet.writeD(_player.getKarma());
		packet.writeD(_player.getMAtkSpd());
		packet.writeD((int) _player.getPAtkSpd());

		packet.writeH(runSpd);
		packet.writeH(walkSpd);
		packet.writeH(swimRun);
		packet.writeH(swimWalk);
		packet.writeH(flyRun);
		packet.writeH(flyWalk);
		packet.writeH(flyRun);
		packet.writeH(flyWalk);
		packet.writeF(moveMult);
		packet.writeF(_player.getAttackSpeedMultiplier());

		packet.writeF(_player.getCollisionRadius());
		packet.writeF(_player.getCollisionHeight());

		packet.writeD(_player.getAppearance().getHairStyle());
		packet.writeD(_player.getAppearance().getHairColor());
		packet.writeD(_player.getAppearance().getFace());
		packet.writeS(_player.getTitle() != null ? _player.getTitle() : "");

		packet.writeD(_player.getClanId());
		packet.writeD(_player.getClanCrestId());
		packet.writeD(_player.getAllyId());
		packet.writeD(_player.getAllyCrestId());

		packet.writeC(_player.isSitting() ? 0x00 : 0x01);
		packet.writeC(_player.isRunning() ? 0x01 : 0x00);
		packet.writeC(_player.isInCombat() ? 0x01 : 0x00);
		packet.writeC(!_player.isInOlympiadMode() && _player.isAlikeDead() ? 0x01 : 0x00);
		packet.writeC(_player.isInvisible() ? 0x01 : 0x00);
		packet.writeC(_player.getMountType().ordinal());
		packet.writeC(_player.getPrivateStoreType().getId());

		packet.writeH(_player.getCubics().size());
		for (int cubicId : _player.getCubics().keySet())
		{
			packet.writeH(cubicId);
		}

		packet.writeC(_player.isInPartyMatchRoom() ? 0x01 : 0x00);
		packet.writeC(_player.isInsideZone(ZoneId.WATER) ? 1 : _player.isFlyingMounted() ? 2 : 0);
		packet.writeH(_player.getRecomHave());
		packet.writeD(_player.getMountNpcId() == 0 ? 0 : _player.getMountNpcId() + 1000000);
		packet.writeD(_player.getClassId().getId());
		packet.writeD(0x00);
		packet.writeC(_player.isMounted() ? 0 : _player.getEnchantEffect());
		packet.writeC(_player.getTeam().getId());
		packet.writeD(_player.getClanCrestLargeId());
		packet.writeC(_player.isNoble() ? 1 : 0);
		packet.writeC(_player.isHero() || (_player.isGM() && Config.GM_HERO_AURA) ? 1 : 0);
		packet.writeC(0x00); // fishing
		packet.writeD(0);
		packet.writeD(0);
		packet.writeD(0);
		packet.writeD(_player.getAppearance().getNameColor());
		packet.writeD(_player.getHeading());
		packet.writeC(_player.getPledgeClass());
		packet.writeH(_player.getPledgeType());
		packet.writeD(_player.getAppearance().getTitleColor());
		packet.writeC(_player.isCursedWeaponEquipped() ? CursedWeaponsManager.getInstance().getLevel(_player.getCursedWeaponEquippedId()) : 0);
		packet.writeD(_player.getClan() != null ? _player.getClan().getReputationScore() : 0);
		packet.writeD(_player.getTransformationId());
		packet.writeD(_player.getAgathionId());
		packet.writeC(0x00);
		packet.writeD((int) Math.round(_player.getCurrentCp()));
		packet.writeD(_player.getMaxHp());
		packet.writeD((int) Math.round(_player.getCurrentHp()));
		packet.writeD(_player.getMaxMp());
		packet.writeD((int) Math.round(_player.getCurrentMp()));
		packet.writeC(0x00);
		packet.writeD(0x00); // abnormalVisualEffects count
		packet.writeC(0x00); // trueHero
		packet.writeC(0x01); // hairAccessory
		packet.writeC(0x00); // abilityPoints
		return true;
	}
}

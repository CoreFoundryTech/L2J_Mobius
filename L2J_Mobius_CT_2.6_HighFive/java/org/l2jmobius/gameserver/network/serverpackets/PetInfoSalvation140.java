package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Summon;
import org.l2jmobius.gameserver.model.actor.instance.PetInstance;
import org.l2jmobius.gameserver.model.actor.instance.ServitorInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PetInfoSalvation140 implements IClientOutgoingPacket
{
	private final Summon _summon;
	private final int _val;

	public PetInfoSalvation140(PetInfo src)
	{
		Summon s = null; int v = 1;
		try
		{
			Field f1 = PetInfo.class.getDeclaredField("_summon"); f1.setAccessible(true); s = (Summon) f1.get(src);
			Field f2 = PetInfo.class.getDeclaredField("_val"); f2.setAccessible(true); v = f2.getInt(src);
		}
		catch (Exception e) {}
		_summon = s; _val = v;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_summon == null) return false;
		OutgoingPackets.PET_INFO.writeId(packet);
		final double moveMul = _summon.getMovementSpeedMultiplier();
		final int runSpd = (int) Math.round(_summon.getRunSpeed() / moveMul);
		final int walkSpd = (int) Math.round(_summon.getWalkSpeed() / moveMul);
		int curFed = 0, maxFed = 0;
		if (_summon.isPet())
		{
			final PetInstance pet = (PetInstance) _summon;
			curFed = pet.getCurrentFed();
			maxFed = pet.getMaxFed();
		}
		else if (_summon.isServitor())
		{
			final ServitorInstance srv = (ServitorInstance) _summon;
			curFed = srv.getLifeTimeRemaining();
			maxFed = srv.getLifeTime();
		}
		packet.writeC(_summon.getSummonType());
		packet.writeD(_summon.getObjectId());
		packet.writeD(_summon.getTemplate().getDisplayId() + 1000000);
		packet.writeD(_summon.getX());
		packet.writeD(_summon.getY());
		packet.writeD(_summon.getZ());
		packet.writeD(_summon.getHeading());
		packet.writeD(_summon.getMAtkSpd());
		packet.writeD((int) _summon.getPAtkSpd());
		packet.writeH(runSpd);
		packet.writeH(walkSpd);
		packet.writeH(runSpd);
		packet.writeH(walkSpd);
		packet.writeH(runSpd);
		packet.writeH(walkSpd);
		packet.writeH(runSpd);
		packet.writeH(walkSpd);
		packet.writeF(moveMul);
		packet.writeF(_summon.getAttackSpeedMultiplier());
		packet.writeF(_summon.getTemplate().getfCollisionRadius());
		packet.writeF(_summon.getTemplate().getfCollisionHeight());
		packet.writeD(_summon.getWeapon());
		packet.writeD(_summon.getArmor());
		packet.writeD(0x00);
		packet.writeC(_summon.isShowSummonAnimation() ? 0x02 : _val);
		packet.writeD(-1);
		packet.writeS(_summon.getName() != null ? _summon.getName() : "");
		packet.writeD(-1);
		packet.writeS(_summon.getTitle() != null ? _summon.getTitle() : "");
		packet.writeC(_summon.getPvpFlag());
		packet.writeD(_summon.getKarma());
		packet.writeD(curFed);
		packet.writeD(maxFed);
		packet.writeD((int) _summon.getCurrentHp());
		packet.writeD(_summon.getMaxHp());
		packet.writeD((int) _summon.getCurrentMp());
		packet.writeD(_summon.getMaxMp());
		packet.writeQ(_summon.getStat().getSp());
		packet.writeC(_summon.getLevel());
		packet.writeQ(_summon.getStat().getExp());
		packet.writeQ(Math.min(_summon.getExpForThisLevel(), _summon.getStat().getExp()));
		packet.writeQ(_summon.getExpForNextLevel());
		packet.writeD(_summon.isPet() ? _summon.getInventory().getTotalWeight() : 0);
		packet.writeD(_summon.getMaxLoad());
		packet.writeD((int) _summon.getPAtk(null));
		packet.writeD((int) _summon.getPDef(null));
		packet.writeD(_summon.getAccuracy());
		packet.writeD(_summon.getEvasionRate(null));
		packet.writeD(_summon.getCriticalHit(null, null));
		packet.writeD((int) _summon.getMAtk(null, null));
		packet.writeD((int) _summon.getMDef(null, null));
		packet.writeD(_summon.getAccuracy());
		packet.writeD(_summon.getEvasionRate(null));
		packet.writeD(_summon.getMCriticalHit(null, null));
		packet.writeD((int) _summon.getMoveSpeed());
		packet.writeD((int) _summon.getPAtkSpd());
		packet.writeD(_summon.getMAtkSpd());
		packet.writeC(0);
		packet.writeC(_summon.getTeam().getId());
		packet.writeC(_summon.getSoulShotsPerHit());
		packet.writeC(_summon.getSpiritShotsPerHit());
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeC(1);
		packet.writeC(4);
		packet.writeH(0);
		int statusMask = _summon.isRunning() ? 0x02 : 0x00;
		if (_summon.isInCombat()) statusMask |= 0x04;
		if (_summon.isAlikeDead()) statusMask |= 0x08;
		packet.writeC(statusMask);
		return true;
	}
}

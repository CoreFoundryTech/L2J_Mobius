package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Summon;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PetStatusUpdateSalvation140 implements IClientOutgoingPacket
{
	private final Summon _summon;
	private final int _curFed;
	private final int _maxFed;

	public PetStatusUpdateSalvation140(PetStatusUpdate src)
	{
		Summon s = null; int cf = 0, mf = 0;
		try
		{
			Field f1 = PetStatusUpdate.class.getDeclaredField("_summon"); f1.setAccessible(true); s = (Summon) f1.get(src);
			Field f2 = PetStatusUpdate.class.getDeclaredField("_curFed"); f2.setAccessible(true); cf = f2.getInt(src);
			Field f3 = PetStatusUpdate.class.getDeclaredField("_maxFed"); f3.setAccessible(true); mf = f3.getInt(src);
		}
		catch (Exception e) {}
		_summon = s; _curFed = cf; _maxFed = mf;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_summon == null) return false;
		OutgoingPackets.PET_STATUS_UPDATE.writeId(packet);
		packet.writeD(_summon.getSummonType());
		packet.writeD(_summon.getObjectId());
		packet.writeD(_summon.getX());
		packet.writeD(_summon.getY());
		packet.writeD(_summon.getZ());
		packet.writeS(_summon.getTitle() != null ? _summon.getTitle() : "");
		packet.writeD(_curFed);
		packet.writeD(_maxFed);
		packet.writeD((int) _summon.getCurrentHp());
		packet.writeD(_summon.getMaxHp());
		packet.writeD((int) _summon.getCurrentMp());
		packet.writeD(_summon.getMaxMp());
		packet.writeD(_summon.getLevel());
		packet.writeQ(_summon.getStat().getExp());
		packet.writeQ(_summon.getExpForThisLevel());
		packet.writeQ(_summon.getExpForNextLevel());
		packet.writeD(0x01);
		return true;
	}
}

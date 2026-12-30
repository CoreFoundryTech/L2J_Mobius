package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PartySmallWindowUpdateSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _member;

	public PartySmallWindowUpdateSalvation140(PartySmallWindowUpdate src)
	{
		PlayerInstance m = null;
		try
		{
			Field f = PartySmallWindowUpdate.class.getDeclaredField("_member");
			f.setAccessible(true);
			m = (PlayerInstance) f.get(src);
		}
		catch (Exception e) {}
		_member = m;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_member == null) return false;
		OutgoingPackets.PARTY_SMALL_WINDOW_UPDATE.writeId(packet);
		packet.writeD(_member.getObjectId());
		packet.writeH(0x03FF);
		packet.writeD((int) _member.getCurrentCp());
		packet.writeD(_member.getMaxCp());
		packet.writeD((int) _member.getCurrentHp());
		packet.writeD(_member.getMaxHp());
		packet.writeD((int) _member.getCurrentMp());
		packet.writeD(_member.getMaxMp());
		packet.writeC(_member.getLevel());
		packet.writeH(_member.getClassId().getId());
		packet.writeC(0x00);
		packet.writeD(_member.getVitalityPoints());
		return true;
	}
}

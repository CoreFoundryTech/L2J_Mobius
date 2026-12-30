package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Party;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PartySmallWindowAddSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _member;
	private final Party _party;

	public PartySmallWindowAddSalvation140(PartySmallWindowAdd src)
	{
		PlayerInstance m = null;
		Party p = null;
		try
		{
			Field f1 = PartySmallWindowAdd.class.getDeclaredField("_member");
			f1.setAccessible(true);
			m = (PlayerInstance) f1.get(src);
			Field f2 = PartySmallWindowAdd.class.getDeclaredField("_party");
			f2.setAccessible(true);
			p = (Party) f2.get(src);
		}
		catch (Exception e) {}
		_member = m;
		_party = p;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_member == null || _party == null) return false;
		OutgoingPackets.PARTY_SMALL_WINDOW_ADD.writeId(packet);
		packet.writeD(_party.getLeaderObjectId());
		packet.writeD(_party.getDistributionType().getId());
		packet.writeD(_member.getObjectId());
		packet.writeS(_member.getName());
		packet.writeD((int) _member.getCurrentCp());
		packet.writeD(_member.getMaxCp());
		packet.writeD((int) _member.getCurrentHp());
		packet.writeD(_member.getMaxHp());
		packet.writeD((int) _member.getCurrentMp());
		packet.writeD(_member.getMaxMp());
		packet.writeD(_member.getVitalityPoints());
		packet.writeC(_member.getLevel());
		packet.writeH(_member.getClassId().getId());
		packet.writeC(0x00);
		packet.writeH(_member.getRace().ordinal());
		return true;
	}
}

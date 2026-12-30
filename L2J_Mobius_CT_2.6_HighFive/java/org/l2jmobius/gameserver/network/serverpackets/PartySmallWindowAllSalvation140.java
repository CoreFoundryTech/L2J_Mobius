package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Party;
import org.l2jmobius.gameserver.model.actor.Summon;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PartySmallWindowAllSalvation140 implements IClientOutgoingPacket
{
	private final Party _party;
	private final PlayerInstance _exclude;

	public PartySmallWindowAllSalvation140(PartySmallWindowAll src)
	{
		Party p = null;
		PlayerInstance ex = null;
		try
		{
			Field f1 = PartySmallWindowAll.class.getDeclaredField("_party");
			f1.setAccessible(true);
			p = (Party) f1.get(src);
			Field f2 = PartySmallWindowAll.class.getDeclaredField("_exclude");
			f2.setAccessible(true);
			ex = (PlayerInstance) f2.get(src);
		}
		catch (Exception e) {}
		_party = p;
		_exclude = ex;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_party == null) return false;
		OutgoingPackets.PARTY_SMALL_WINDOW_ALL.writeId(packet);
		packet.writeD(_party.getLeaderObjectId());
		packet.writeC(_party.getDistributionType().getId());
		packet.writeC(_party.getMemberCount() - 1);
		for (PlayerInstance member : _party.getMembers())
		{
			if ((member != null) && (member != _exclude))
			{
				packet.writeD(member.getObjectId());
				packet.writeS(member.getName());
				packet.writeD((int) member.getCurrentCp());
				packet.writeD(member.getMaxCp());
				packet.writeD((int) member.getCurrentHp());
				packet.writeD(member.getMaxHp());
				packet.writeD((int) member.getCurrentMp());
				packet.writeD(member.getMaxMp());
				packet.writeD(member.getVitalityPoints());
				packet.writeC(member.getLevel());
				packet.writeH(member.getClassId().getId());
				packet.writeC(0x01);
				packet.writeH(member.getRace().ordinal());
				final Summon pet = member.getSummon();
				packet.writeD(pet != null ? 1 : 0);
				if (pet != null)
				{
					packet.writeD(pet.getObjectId());
					packet.writeD(pet.getId() + 1000000);
					packet.writeC(pet.getSummonType());
					packet.writeS(pet.getName());
					packet.writeD((int) pet.getCurrentHp());
					packet.writeD(pet.getMaxHp());
					packet.writeD((int) pet.getCurrentMp());
					packet.writeD(pet.getMaxMp());
					packet.writeC(pet.getLevel());
				}
			}
		}
		return true;
	}
}

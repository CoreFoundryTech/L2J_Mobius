package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.skills.Skill;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class SkillListSalvation140 implements IClientOutgoingPacket
{
	private final Collection<Skill> _skills;
	private final PlayerInstance _player;

	public SkillListSalvation140(PlayerInstance player)
	{
		_player = player;
		_skills = player.getAllSkills();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.SKILL_LIST.writeId(packet);
		packet.writeD(_skills.size());
		for (Skill skill : _skills)
		{
			packet.writeD(skill.isPassive() ? 1 : 0);
			packet.writeH(skill.getDisplayLevel());
			packet.writeH(0); // subLevel
			packet.writeD(skill.getDisplayId());
			packet.writeD(-1);
			packet.writeC(false ? 1 : 0);
			packet.writeC(0); // canEnchant
		}
		packet.writeD(0); // lastLearnedSkillId
		return true;
	}
}

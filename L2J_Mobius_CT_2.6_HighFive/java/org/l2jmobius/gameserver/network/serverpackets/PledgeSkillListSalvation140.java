package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.skills.Skill;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeSkillListSalvation140 implements IClientOutgoingPacket
{
	private final Skill[] _skills;
	private final List<PledgeSkillList.SubPledgeSkill> _subSkills;

	@SuppressWarnings("unchecked")
	public PledgeSkillListSalvation140(PledgeSkillList src)
	{
		Skill[] sk = new Skill[0];
		List<PledgeSkillList.SubPledgeSkill> sub = Collections.emptyList();
		try
		{
			Field f1 = PledgeSkillList.class.getDeclaredField("_skills"); f1.setAccessible(true); sk = (Skill[]) f1.get(src);
			Field f2 = PledgeSkillList.class.getDeclaredField("_subSkills"); f2.setAccessible(true); sub = (List<PledgeSkillList.SubPledgeSkill>) f2.get(src);
		}
		catch (Exception e) {}
		_skills = sk != null ? sk : new Skill[0];
		_subSkills = sub != null ? sub : Collections.emptyList();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PLEDGE_SKILL_LIST.writeId(packet);
		packet.writeD(_skills.length);
		packet.writeD(_subSkills.size());
		for (Skill sk : _skills)
		{
			packet.writeD(sk.getDisplayId());
			packet.writeH(sk.getDisplayLevel());
			packet.writeH(0x00);
		}
		for (PledgeSkillList.SubPledgeSkill sk : _subSkills)
		{
			packet.writeD(sk._subType);
			packet.writeD(sk._skillId);
			packet.writeH(sk._skillLvl);
			packet.writeH(0x00);
		}
		return true;
	}
}

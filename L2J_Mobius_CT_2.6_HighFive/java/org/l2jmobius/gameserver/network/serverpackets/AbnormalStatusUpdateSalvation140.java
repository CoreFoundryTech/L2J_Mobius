package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.skills.BuffInfo;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class AbnormalStatusUpdateSalvation140 implements IClientOutgoingPacket
{
	private final List<BuffInfo> _effects;

	public AbnormalStatusUpdateSalvation140(AbnormalStatusUpdate src)
	{
		_effects = src.getEffects();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ABNORMAL_STATUS_UPDATE.writeId(packet);
		packet.writeH(_effects.size());
		for (BuffInfo info : _effects)
		{
			if ((info != null) && info.isInUse())
			{
				packet.writeD(info.getSkill().getDisplayId());
				packet.writeH(info.getSkill().getDisplayLevel());
				packet.writeH(0x00); // subLevel
				packet.writeD(info.getSkill().getAbnormalType().ordinal());
				writeOptionalD(packet, info.getSkill().isToggle() ? -1 : info.getTime());
			}
		}
		return true;
	}
}

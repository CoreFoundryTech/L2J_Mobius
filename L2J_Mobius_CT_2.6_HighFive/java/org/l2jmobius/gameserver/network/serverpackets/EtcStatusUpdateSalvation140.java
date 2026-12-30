package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.zone.ZoneId;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class EtcStatusUpdateSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;

	public EtcStatusUpdateSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ETC_STATUS_UPDATE.writeId(packet);
		int mask = _player.getMessageRefusal() || _player.isChatBanned() || _player.isSilenceMode() ? 1 : 0;
		mask |= _player.isInsideZone(ZoneId.DANGER_AREA) ? 2 : 0;
		mask |= _player.hasCharmOfCourage() ? 4 : 0;
		packet.writeC(_player.getCharges());
		packet.writeD(_player.getWeightPenalty());
		packet.writeC(_player.getExpertiseWeaponPenalty());
		packet.writeC(_player.getExpertiseArmorPenalty());
		packet.writeC(0);
		packet.writeC(_player.getChargedSouls());
		packet.writeC(mask);
		return true;
	}
}

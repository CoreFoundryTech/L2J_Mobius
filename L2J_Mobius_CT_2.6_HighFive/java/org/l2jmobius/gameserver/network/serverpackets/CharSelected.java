package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.GameTimeController;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.ClientProtocolProfile;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class CharSelected implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final int _sessionId;
	private final ClientProtocolProfile _profile;

	public CharSelected(PlayerInstance player, int sessionId)
	{
		this(player, sessionId, ClientProtocolProfile.HIGH_FIVE);
	}

	public CharSelected(PlayerInstance player, int sessionId, ClientProtocolProfile profile)
	{
		_player = player;
		_sessionId = sessionId;
		_profile = profile;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.CHARACTER_SELECTED.writeId(packet);

		packet.writeS(_player.getName());
		packet.writeD(_player.getObjectId());
		packet.writeS(_player.getTitle());
		packet.writeD(_sessionId);
		packet.writeD(_player.getClanId());
		packet.writeD(0x00);
		packet.writeD(_player.getAppearance().getSex() ? 1 : 0);
		packet.writeD(_player.getRace().ordinal());
		packet.writeD(_player.getClassId().getId());
		packet.writeD(0x01);
		packet.writeD(_player.getX());
		packet.writeD(_player.getY());
		packet.writeD(_player.getZ());
		packet.writeF(_player.getCurrentHp());
		packet.writeF(_player.getCurrentMp());

		if (_profile == ClientProtocolProfile.SALVATION_140)
		{
			packet.writeQ(_player.getSp());
			packet.writeQ(_player.getExp());
			packet.writeD(_player.getLevel());
			packet.writeD(_player.getKarma());
			packet.writeD(_player.getPkKills());
			packet.writeD(GameTimeController.getInstance().getGameTime() % (24 * 60));
			packet.writeD(0x00);
			packet.writeD(_player.getClassId().getId());
			packet.writeB(new byte[16]);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeD(0x00);
			packet.writeB(new byte[28]);
			packet.writeD(0x00);
			return true;
		}

		packet.writeD((int) _player.getSp());
		packet.writeQ(_player.getExp());
		packet.writeD(_player.getLevel());
		packet.writeD(_player.getKarma());
		packet.writeD(_player.getPkKills());
		packet.writeD(_player.getINT());
		packet.writeD(_player.getSTR());
		packet.writeD(_player.getCON());
		packet.writeD(_player.getMEN());
		packet.writeD(_player.getDEX());
		packet.writeD(_player.getWIT());
		packet.writeD(GameTimeController.getInstance().getGameTime() % (24 * 60));
		packet.writeD(0x00);
		packet.writeD(_player.getClassId().getId());
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeD(0x00);
		packet.writeB(new byte[64]);
		packet.writeD(0x00);
		return true;
	}
}

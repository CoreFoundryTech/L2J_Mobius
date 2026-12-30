package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.data.sql.impl.CharNameTable;
import org.l2jmobius.gameserver.model.World;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class FriendListSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;

	public FriendListSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.L2_FRIEND_LIST.writeId(packet);
		packet.writeD(_player.getFriendList().size());
		for (int objId : _player.getFriendList())
		{
			final String name = CharNameTable.getInstance().getNameById(objId);
			final PlayerInstance target = World.getInstance().getPlayer(objId);
			final boolean online = (target != null);
			final int level = online ? target.getLevel() : 0;
			final int classId = online ? target.getClassId().getId() : 0;
			packet.writeD(objId);
			packet.writeS(name != null ? name : "");
			packet.writeD(online ? 0x01 : 0x00);
			packet.writeD(online ? objId : 0x00);
			packet.writeD(level);
			packet.writeD(classId);
			packet.writeH(0x00);
		}
		return true;
	}
}

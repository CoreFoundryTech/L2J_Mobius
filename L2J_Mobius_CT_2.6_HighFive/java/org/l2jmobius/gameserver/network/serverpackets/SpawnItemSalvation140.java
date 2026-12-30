package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class SpawnItemSalvation140 implements IClientOutgoingPacket
{
	private final SpawnItem _src;

	public SpawnItemSalvation140(SpawnItem src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final ItemInstance item = _src.getItem();
		OutgoingPackets.SPAWN_ITEM.writeId(packet);
		packet.writeD(item.getObjectId());
		packet.writeD(item.getDisplayId());
		packet.writeD(item.getX());
		packet.writeD(item.getY());
		packet.writeD(item.getZ());
		packet.writeD(item.isStackable() ? 0x01 : 0x00);
		packet.writeQ(item.getCount());
		packet.writeD(0x00);
		packet.writeC(item.getEnchantLevel());
		packet.writeC(item.isAugmented() ? 1 : 0);
		packet.writeC(0x00);
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class DropItemSalvation140 implements IClientOutgoingPacket
{
	private final DropItem _src;

	public DropItemSalvation140(DropItem src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final ItemInstance item = _src.getDropItem();
		OutgoingPackets.DROP_ITEM.writeId(packet);
		packet.writeD(_src.getDropperObjId());
		packet.writeD(item.getObjectId());
		packet.writeD(item.getDisplayId());
		packet.writeD(item.getX());
		packet.writeD(item.getY());
		packet.writeD(item.getZ());
		packet.writeC(item.isStackable() ? 0x01 : 0x00);
		packet.writeQ(item.getCount());
		packet.writeC(0x00);
		packet.writeC(item.getEnchantLevel());
		packet.writeC(item.isAugmented() ? 1 : 0);
		packet.writeC(0x00);
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.ItemInfo;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class InventoryUpdateSalvation140 implements IClientOutgoingPacket
{
	private final Collection<ItemInfo> _items;

	public InventoryUpdateSalvation140(AbstractInventoryUpdate src)
	{
		_items = src.getItems();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.INVENTORY_UPDATE.writeId(packet);
		packet.writeC(0x00); // 140
		packet.writeD(0x00); // 140
		packet.writeD(_items.size()); // 140
		for (ItemInfo item : _items)
		{
			packet.writeH(item.getChange());
			packet.writeC(0x00); // mask
			packet.writeD(item.getObjectId());
			packet.writeD(item.getItem().getDisplayId());
			packet.writeC(item.getItem().isQuestItem() || (item.getEquipped() == 1) ? 0xFF : item.getLocation());
			packet.writeQ(item.getCount());
			packet.writeC(item.getItem().getType2());
			packet.writeC(item.getCustomType1());
			packet.writeH(item.getEquipped());
			packet.writeQ(item.getItem().getBodyPart());
			packet.writeC(item.getEnchant());
			packet.writeC(0x01);
			packet.writeD(item.getMana());
			packet.writeD(item.getTime());
			packet.writeC(0x01);
			packet.writeC(0x00); // 140
			packet.writeC(0x00); // 140
		}
		return true;
	}
}

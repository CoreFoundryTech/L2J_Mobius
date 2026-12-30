package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ItemListSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final List<ItemInstance> _items = new ArrayList<>();

	public ItemListSalvation140(int sendType, PlayerInstance player)
	{
		_sendType = sendType;
		for (ItemInstance item : player.getInventory().getItems())
		{
			if (!item.isQuestItem())
			{
				_items.add(item);
			}
		}
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ITEM_LIST.writeId(packet);
		if (_sendType == 2)
		{
			packet.writeC(0x02);
			packet.writeD(_items.size());
			packet.writeD(_items.size());
			for (ItemInstance item : _items)
			{
				packet.writeC(0x00); // mask
				packet.writeD(item.getObjectId());
				packet.writeD(item.getDisplayId());
				packet.writeC(item.isEquipped() ? 0xFF : item.getLocationSlot());
				packet.writeQ(item.getCount());
				packet.writeC(item.getItem().getType2());
				packet.writeC(item.getCustomType1());
				packet.writeH(item.isEquipped() ? 0x01 : 0x00);
				packet.writeQ(item.getItem().getBodyPart());
				packet.writeC(item.getEnchantLevel());
				packet.writeC(0x01);
				packet.writeD(item.getMana());
				packet.writeD(item.isTimeLimitedItem() ? (int) (item.getRemainingTime() / 1000) : -9999);
				packet.writeC(0x01); // available
				packet.writeC(0x00); // 140
				packet.writeC(0x00); // 140
			}
		}
		else
		{
			packet.writeC(0x01);
			packet.writeD(0x00);
			packet.writeD(_items.size());
		}
		packet.writeH(0x00); // inventory block size
		return true;
	}
}

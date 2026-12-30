package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public class ExQuestItemListSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final List<ItemInstance> _items = new ArrayList<>();

	public ExQuestItemListSalvation140(int sendType, PlayerInstance player)
	{
		_sendType = sendType;
		for (ItemInstance item : player.getInventory().getItems())
		{
			if (item.isQuestItem())
			{
				_items.add(item);
			}
		}
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xC7);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(_items.size());
		}
		else
		{
			packet.writeH(0x00);
		}
		packet.writeD(_items.size());
		if (_sendType == 2)
		{
			for (ItemInstance item : _items)
			{
				packet.writeC(0x00);
				packet.writeD(item.getObjectId());
				packet.writeD(item.getDisplayId());
				packet.writeC(0xFF);
				packet.writeQ(item.getCount());
				packet.writeC(item.getItem().getType2());
				packet.writeC(item.getCustomType1());
				packet.writeH(0x00);
				packet.writeQ(item.getItem().getBodyPart());
				packet.writeC(item.getEnchantLevel());
				packet.writeC(0x01);
				packet.writeD(item.getMana());
				packet.writeD(-9999);
				packet.writeC(0x01);
				packet.writeC(0x00);
				packet.writeC(0x00);
			}
		}
		packet.writeH(0x00);
		return true;
	}
}

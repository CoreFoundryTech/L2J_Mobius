package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public class ExReplyPostItemListSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final ItemInstance[] _items;

	public ExReplyPostItemListSalvation140(int sendType, ExReplyPostItemList src)
	{
		_sendType = sendType;
		ItemInstance[] it = new ItemInstance[0];
		try { Field f = ExReplyPostItemList.class.getDeclaredField("_itemList"); f.setAccessible(true); ItemInstance[] t = (ItemInstance[]) f.get(src); if (t != null) it = t; } catch (Exception e) {}
		_items = it;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xB3);
		packet.writeC(_sendType);
		packet.writeD(_items.length);
		if (_sendType == 2)
		{
			packet.writeD(_items.length);
			for (ItemInstance item : _items)
			{
				Salvation140ItemWriter.writeItem(packet, item);
			}
		}
		return true;
	}
}

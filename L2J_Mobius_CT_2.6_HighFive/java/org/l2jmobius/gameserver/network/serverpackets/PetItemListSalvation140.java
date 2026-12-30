package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PetItemListSalvation140 implements IClientOutgoingPacket
{
	private final ItemInstance[] _items;

	public PetItemListSalvation140(PetItemList src)
	{
		ItemInstance[] it = new ItemInstance[0];
		try { Field f = PetItemList.class.getDeclaredField("_items"); f.setAccessible(true); ItemInstance[] t = (ItemInstance[]) f.get(src); if (t != null) it = t; } catch (Exception e) {}
		_items = it;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PET_ITEM_LIST.writeId(packet);
		packet.writeH(_items.length);
		for (ItemInstance item : _items)
		{
			Salvation140ItemWriter.writeItem(packet, item);
		}
		return true;
	}
}

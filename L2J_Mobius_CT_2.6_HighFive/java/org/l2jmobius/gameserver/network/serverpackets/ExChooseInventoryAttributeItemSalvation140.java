package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public class ExChooseInventoryAttributeItemSalvation140 implements IClientOutgoingPacket
{
	private final int _itemId, _level;
	private final byte _attr;
	private final long _count;

	public ExChooseInventoryAttributeItemSalvation140(ExChooseInventoryAttributeItem src, PlayerInstance player)
	{
		int id = 0, lvl = 0; byte attr = -1;
		try
		{
			Field f1 = ExChooseInventoryAttributeItem.class.getDeclaredField("_itemId"); f1.setAccessible(true); id = f1.getInt(src);
			Field f2 = ExChooseInventoryAttributeItem.class.getDeclaredField("_atribute"); f2.setAccessible(true); attr = f2.getByte(src);
			Field f3 = ExChooseInventoryAttributeItem.class.getDeclaredField("_level"); f3.setAccessible(true); lvl = f3.getInt(src);
		}
		catch (Exception e) {}
		_itemId = id; _attr = attr; _level = lvl;
		final ItemInstance stone = (player != null) ? player.getInventory().getItemByItemId(id) : null;
		_count = (stone != null) ? stone.getCount() : 1;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x63);
		packet.writeD(_itemId);
		packet.writeQ(_count);
		packet.writeD(_attr == 0 ? 1 : 0);
		packet.writeD(_attr == 1 ? 1 : 0);
		packet.writeD(_attr == 2 ? 1 : 0);
		packet.writeD(_attr == 3 ? 1 : 0);
		packet.writeD(_attr == 4 ? 1 : 0);
		packet.writeD(_attr == 5 ? 1 : 0);
		packet.writeD(_level);
		packet.writeD(0); // eligible items count (0 = client allows normal selection)
		return true;
	}
}

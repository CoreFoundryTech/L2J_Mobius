package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.multisell.Entry;
import org.l2jmobius.gameserver.model.multisell.Ingredient;
import org.l2jmobius.gameserver.model.multisell.ListContainer;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class MultiSellListSalvation140 implements IClientOutgoingPacket
{
	private static final int PAGE_SIZE = 40;
	private int _size;
	private int _index;
	private final ListContainer _list;
	private final boolean _finished;

	public MultiSellListSalvation140(MultiSellList src)
	{
		int size = 0;
		int index = 0;
		ListContainer list = null;
		boolean finished = true;
		try
		{
			Field f1 = MultiSellList.class.getDeclaredField("_size");
			f1.setAccessible(true);
			size = f1.getInt(src);
			Field f2 = MultiSellList.class.getDeclaredField("_index");
			f2.setAccessible(true);
			index = f2.getInt(src);
			Field f3 = MultiSellList.class.getDeclaredField("_list");
			f3.setAccessible(true);
			list = (ListContainer) f3.get(src);
			Field f4 = MultiSellList.class.getDeclaredField("_finished");
			f4.setAccessible(true);
			finished = f4.getBoolean(src);
		}
		catch (Exception e) {}
		_size = size;
		_index = index;
		_list = list;
		_finished = finished;
	}

	private static void writeEmptyExtra(PacketWriter packet)
	{
		// augment (2x D)
		packet.writeD(0);
		packet.writeD(0);
		// elemental (8x H)
		packet.writeH(-2);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		// ensoul (2x C)
		packet.writeC(0);
		packet.writeC(0);
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_list == null) return false;
		OutgoingPackets.MULTI_SELL_LIST.writeId(packet);
		packet.writeC(0x00);
		packet.writeD(_list.getListId());
		packet.writeC(0x00);
		packet.writeD(1 + (_index / PAGE_SIZE));
		packet.writeD(_finished ? 0x01 : 0x00);
		packet.writeD(PAGE_SIZE);
		packet.writeD(_size);
		packet.writeC(0x00);
		packet.writeC(0x00);
		packet.writeD(0x20);

		int remaining = _size;
		int idx = _index;
		while (remaining-- > 0)
		{
			final Entry ent = _list.getEntries().get(idx++);
			packet.writeD(ent.getEntryId());
			packet.writeC(ent.isStackable() ? 1 : 0);
			packet.writeH(0); // enchant
			writeEmptyExtra(packet);

			packet.writeH(ent.getProducts().size());
			packet.writeH(ent.getIngredients().size());

			for (Ingredient ing : ent.getProducts())
			{
				packet.writeD(ing.getItemId());
				if (ing.getTemplate() != null)
				{
					packet.writeQ(ing.getTemplate().getBodyPart());
					packet.writeH(ing.getTemplate().getType2());
				}
				else
				{
					packet.writeQ(0);
					packet.writeH(65535);
				}
				packet.writeQ(ing.getItemCount());
				packet.writeH(ing.getItemInfo() != null ? ing.getItemInfo().getEnchantLevel() : 0);
				packet.writeD(100); // chance
				writeEmptyExtra(packet);
			}

			for (Ingredient ing : ent.getIngredients())
			{
				packet.writeD(ing.getItemId());
				packet.writeH(ing.getTemplate() != null ? ing.getTemplate().getType2() : 65535);
				packet.writeQ(ing.getItemCount());
				packet.writeH(ing.getItemInfo() != null ? ing.getItemInfo().getEnchantLevel() : 0);
				writeEmptyExtra(packet);
			}
		}
		return true;
	}
}

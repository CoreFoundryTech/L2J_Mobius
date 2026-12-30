package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PrivateStoreListBuySalvation140 implements IClientOutgoingPacket
{
	private final int _objId;
	private final long _playerAdena;
	private final Collection<TradeItem> _items;

	@SuppressWarnings("unchecked")
	public PrivateStoreListBuySalvation140(PrivateStoreListBuy src)
	{
		int obj = 0; long adena = 0; Collection<TradeItem> it = Collections.emptyList();
		try
		{
			Field f1 = PrivateStoreListBuy.class.getDeclaredField("_objId"); f1.setAccessible(true); obj = f1.getInt(src);
			Field f2 = PrivateStoreListBuy.class.getDeclaredField("_playerAdena"); f2.setAccessible(true); adena = f2.getLong(src);
			Field f3 = PrivateStoreListBuy.class.getDeclaredField("_items"); f3.setAccessible(true); Collection<TradeItem> t = (Collection<TradeItem>) f3.get(src); if (t != null) it = t;
		}
		catch (Exception e) {}
		_objId = obj; _playerAdena = adena; _items = it;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PRIVATE_STORE_BUY_LIST.writeId(packet);
		packet.writeD(_objId);
		packet.writeQ(_playerAdena);
		packet.writeD(0x00);
		packet.writeD(_items.size());
		int slot = 0;
		for (TradeItem item : _items)
		{
			slot++;
			Salvation140ItemWriter.writeTradeItem(packet, item);
			packet.writeD(slot);
			packet.writeQ(item.getPrice());
			packet.writeQ(item.getItem().getReferencePrice() * 2);
			packet.writeQ(item.getStoreCount());
		}
		return true;
	}
}

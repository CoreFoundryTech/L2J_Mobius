package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PrivateStoreManageListBuySalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final int _objId;
	private final long _playerAdena;
	private final ItemInstance[] _itemList;
	private final TradeItem[] _buyList;

	public PrivateStoreManageListBuySalvation140(int sendType, PrivateStoreManageListBuy src)
	{
		_sendType = sendType;
		int obj = 0; long adena = 0;
		ItemInstance[] il = new ItemInstance[0];
		TradeItem[] bl = new TradeItem[0];
		try
		{
			Field f1 = PrivateStoreManageListBuy.class.getDeclaredField("_objId"); f1.setAccessible(true); obj = f1.getInt(src);
			Field f2 = PrivateStoreManageListBuy.class.getDeclaredField("_playerAdena"); f2.setAccessible(true); adena = f2.getLong(src);
			Field f3 = PrivateStoreManageListBuy.class.getDeclaredField("_itemList"); f3.setAccessible(true); ItemInstance[] t1 = (ItemInstance[]) f3.get(src); if (t1 != null) il = t1;
			Field f4 = PrivateStoreManageListBuy.class.getDeclaredField("_buyList"); f4.setAccessible(true); TradeItem[] t2 = (TradeItem[]) f4.get(src); if (t2 != null) bl = t2;
		}
		catch (Exception e) {}
		_objId = obj; _playerAdena = adena; _itemList = il; _buyList = bl;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PRIVATE_STORE_BUY_MANAGE_LIST.writeId(packet);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(_itemList.length);
			packet.writeD(_itemList.length);
			for (ItemInstance item : _itemList)
			{
				Salvation140ItemWriter.writeItem(packet, item);
				packet.writeQ(item.getItem().getReferencePrice() * 2);
			}
		}
		else
		{
			packet.writeD(_objId);
			packet.writeQ(_playerAdena);
			packet.writeD(_buyList.length);
			for (TradeItem item : _buyList)
			{
				Salvation140ItemWriter.writeTradeItem(packet, item);
				packet.writeQ(item.getPrice());
				packet.writeQ(item.getItem().getReferencePrice() * 2);
				packet.writeQ(item.getCount());
			}
			packet.writeD(0x00);
		}
		return true;
	}
}

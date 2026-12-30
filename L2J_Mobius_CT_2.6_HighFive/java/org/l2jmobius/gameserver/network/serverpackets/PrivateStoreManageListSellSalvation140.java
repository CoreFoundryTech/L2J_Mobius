package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PrivateStoreManageListSellSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final int _objId;
	private final long _playerAdena;
	private final boolean _packageSale;
	private final TradeItem[] _itemList;
	private final TradeItem[] _sellList;

	public PrivateStoreManageListSellSalvation140(int sendType, PrivateStoreManageListSell src)
	{
		_sendType = sendType;
		int obj = 0; long adena = 0; boolean pkg = false;
		TradeItem[] il = new TradeItem[0], sl = new TradeItem[0];
		try
		{
			Field f1 = PrivateStoreManageListSell.class.getDeclaredField("_objId"); f1.setAccessible(true); obj = f1.getInt(src);
			Field f2 = PrivateStoreManageListSell.class.getDeclaredField("_playerAdena"); f2.setAccessible(true); adena = f2.getLong(src);
			Field f3 = PrivateStoreManageListSell.class.getDeclaredField("_packageSale"); f3.setAccessible(true); pkg = f3.getBoolean(src);
			Field f4 = PrivateStoreManageListSell.class.getDeclaredField("_itemList"); f4.setAccessible(true); TradeItem[] t1 = (TradeItem[]) f4.get(src); if (t1 != null) il = t1;
			Field f5 = PrivateStoreManageListSell.class.getDeclaredField("_sellList"); f5.setAccessible(true); TradeItem[] t2 = (TradeItem[]) f5.get(src); if (t2 != null) sl = t2;
		}
		catch (Exception e) {}
		_objId = obj; _playerAdena = adena; _packageSale = pkg; _itemList = il; _sellList = sl;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xA0);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(_itemList.length);
			packet.writeD(_itemList.length);
			for (TradeItem item : _itemList)
			{
				Salvation140ItemWriter.writeTradeItem(packet, item);
				packet.writeQ(item.getItem().getReferencePrice() * 2);
			}
		}
		else
		{
			packet.writeD(_objId);
			packet.writeD(_packageSale ? 1 : 0);
			packet.writeQ(_playerAdena);
			packet.writeD(_sellList.length);
			for (TradeItem item : _sellList)
			{
				Salvation140ItemWriter.writeTradeItem(packet, item);
				packet.writeQ(item.getPrice());
				packet.writeQ(item.getItem().getReferencePrice() * 2);
			}
			packet.writeD(0x00);
		}
		return true;
	}
}

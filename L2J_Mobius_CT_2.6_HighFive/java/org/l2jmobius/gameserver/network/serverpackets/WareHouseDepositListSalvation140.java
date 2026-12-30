package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class WareHouseDepositListSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final int _whType;
	private final long _playerAdena;
	private final List<ItemInstance> _items;

	@SuppressWarnings("unchecked")
	public WareHouseDepositListSalvation140(int sendType, WareHouseDepositList src)
	{
		_sendType = sendType;
		int wh = 1;
		long adena = 0;
		List<ItemInstance> items = Collections.emptyList();
		try
		{
			Field f1 = WareHouseDepositList.class.getDeclaredField("_whType");
			f1.setAccessible(true);
			wh = f1.getInt(src);
			Field f2 = WareHouseDepositList.class.getDeclaredField("_playerAdena");
			f2.setAccessible(true);
			adena = f2.getLong(src);
			Field f3 = WareHouseDepositList.class.getDeclaredField("_items");
			f3.setAccessible(true);
			items = (List<ItemInstance>) f3.get(src);
		}
		catch (Exception e) {}
		_whType = wh;
		_playerAdena = adena;
		_items = items;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.WAREHOUSE_DEPOSIT_LIST.writeId(packet);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(_whType);
			packet.writeD(_items.size());
			for (ItemInstance item : _items)
			{
				Salvation140ItemWriter.writeItem(packet, item);
				packet.writeD(item.getObjectId());
			}
		}
		else
		{
			packet.writeH(_whType);
			packet.writeQ(_playerAdena);
			packet.writeD(0);
			packet.writeD(_items.size());
		}
		return true;
	}
}

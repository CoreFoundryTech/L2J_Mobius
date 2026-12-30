package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class WareHouseWithdrawalListSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final int _whType;
	private final long _playerAdena;
	private final int _invSize;
	private final ItemInstance[] _items;

	public WareHouseWithdrawalListSalvation140(int sendType, WareHouseWithdrawalList src, PlayerInstance player)
	{
		_sendType = sendType;
		_invSize = player != null ? player.getInventory().getSize() : 0;
		int wh = 1;
		long adena = 0;
		ItemInstance[] items = new ItemInstance[0];
		try
		{
			Field f1 = WareHouseWithdrawalList.class.getDeclaredField("_whType");
			f1.setAccessible(true);
			wh = f1.getInt(src);
			Field f2 = WareHouseWithdrawalList.class.getDeclaredField("_playerAdena");
			f2.setAccessible(true);
			adena = f2.getLong(src);
			Field f3 = WareHouseWithdrawalList.class.getDeclaredField("_items");
			f3.setAccessible(true);
			ItemInstance[] tmp = (ItemInstance[]) f3.get(src);
			if (tmp != null) items = tmp;
		}
		catch (Exception e) {}
		_whType = wh;
		_playerAdena = adena;
		_items = items;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.WAREHOUSE_WITHDRAW_LIST.writeId(packet);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeH(0x00);
			packet.writeD(_invSize);
			packet.writeD(_items.length);
			for (ItemInstance item : _items)
			{
				Salvation140ItemWriter.writeItem(packet, item);
				packet.writeD(item.getObjectId());
				packet.writeD(0x00);
				packet.writeD(0x00);
			}
		}
		else
		{
			packet.writeH(_whType);
			packet.writeQ(_playerAdena);
			packet.writeD(_invSize);
			packet.writeD(_items.length);
		}
		return true;
	}
}

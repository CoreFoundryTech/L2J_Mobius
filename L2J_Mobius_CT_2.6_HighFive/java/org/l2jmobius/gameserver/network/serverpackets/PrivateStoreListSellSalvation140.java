package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PrivateStoreListSellSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final PlayerInstance _seller;

	public PrivateStoreListSellSalvation140(PrivateStoreListSell src)
	{
		PlayerInstance p = null, s = null;
		try
		{
			Field f1 = PrivateStoreListSell.class.getDeclaredField("_player"); f1.setAccessible(true); p = (PlayerInstance) f1.get(src);
			Field f2 = PrivateStoreListSell.class.getDeclaredField("_seller"); f2.setAccessible(true); s = (PlayerInstance) f2.get(src);
		}
		catch (Exception e) {}
		_player = p; _seller = s;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_player == null || _seller == null) return false;
		packet.writeC(0xA1);
		packet.writeD(_seller.getObjectId());
		packet.writeD(_seller.getSellList().isPackaged() ? 1 : 0);
		packet.writeQ(_player.getAdena());
		packet.writeD(0x00);
		final TradeItem[] items = _seller.getSellList().getItems();
		packet.writeD(items.length);
		for (TradeItem item : items)
		{
			Salvation140ItemWriter.writeTradeItem(packet, item);
			packet.writeQ(item.getPrice());
			packet.writeQ(item.getItem().getReferencePrice() * 2);
		}
		return true;
	}
}

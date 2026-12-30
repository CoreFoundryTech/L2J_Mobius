package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public final class Salvation140ItemWriter
{
	private Salvation140ItemWriter()
	{
	}

	public static void writeItem(PacketWriter packet, ItemInstance item)
	{
		packet.writeC(0x00); // mask
		packet.writeD(item.getObjectId());
		packet.writeD(item.getDisplayId());
		packet.writeC(item.isEquipped() || item.isQuestItem() ? 0xFF : item.getLocationSlot());
		packet.writeQ(item.getCount());
		packet.writeC(item.getItem().getType2());
		packet.writeC(item.getCustomType1());
		packet.writeH(item.isEquipped() ? 0x01 : 0x00);
		packet.writeQ(item.getItem().getBodyPart());
		packet.writeC(item.getEnchantLevel());
		packet.writeC(0x01);
		packet.writeD(item.getMana());
		packet.writeD(item.isTimeLimitedItem() ? (int) (item.getRemainingTime() / 1000) : -9999);
		packet.writeC(0x01);
		packet.writeC(0x00);
		packet.writeC(0x00);
	}

	public static void writeTradeItem(PacketWriter packet, TradeItem item)
	{
		packet.writeC(0x00); // mask
		packet.writeD(item.getObjectId());
		packet.writeD(item.getItem().getDisplayId());
		packet.writeC(0xFF);
		packet.writeQ(item.getCount());
		packet.writeC(item.getItem().getType2());
		packet.writeC(item.getCustomType1());
		packet.writeH(0x00);
		packet.writeQ(item.getItem().getBodyPart());
		packet.writeC(item.getEnchant());
		packet.writeC(0x01);
		packet.writeD(-1);
		packet.writeD(-9999);
		packet.writeC(0x01);
		packet.writeC(0x00);
		packet.writeC(0x00);
	}
}

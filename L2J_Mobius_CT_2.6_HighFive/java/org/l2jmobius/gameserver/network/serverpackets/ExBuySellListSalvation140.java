package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public class ExBuySellListSalvation140 implements IClientOutgoingPacket
{
	private final ExBuySellList _src;
	private final int _inventorySlots;

	public ExBuySellListSalvation140(ExBuySellList src, PlayerInstance player)
	{
		_src = src;
		int cnt = 0;
		for (var it : player.getInventory().getItems())
		{
			if (!it.isQuestItem()) cnt++;
		}
		_inventorySlots = cnt;
	}

	private void writeSalvationItem(PacketWriter packet, ItemInstance item)
	{
		packet.writeC(0x00);
		packet.writeD(item.getObjectId());
		packet.writeD(item.getDisplayId());
		packet.writeC(item.isEquipped() ? 0xFF : item.getLocationSlot());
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

	@Override
	public boolean write(PacketWriter packet)
	{
		final ItemInstance[] sell = _src.getSellList();
		final ItemInstance[] refund = _src.getRefundList();
		packet.writeC(0xFE);
		packet.writeH(0xB8);
		packet.writeD(0x01); // Type SELL
		packet.writeD(_inventorySlots);
		if (sell != null)
		{
			packet.writeH(sell.length);
			for (ItemInstance item : sell)
			{
				writeSalvationItem(packet, item);
				packet.writeQ(item.getItem().getReferencePrice() / 2);
			}
		}
		else
		{
			packet.writeH(0x00);
		}
		if ((refund != null) && (refund.length > 0))
		{
			packet.writeH(refund.length);
			int i = 0;
			for (ItemInstance item : refund)
			{
				writeSalvationItem(packet, item);
				packet.writeD(i++);
				packet.writeQ((item.getItem().getReferencePrice() / 2) * item.getCount());
			}
		}
		else
		{
			packet.writeH(0x00);
		}
		packet.writeC(_src.isDone() ? 0x01 : 0x00);
		return true;
	}
}

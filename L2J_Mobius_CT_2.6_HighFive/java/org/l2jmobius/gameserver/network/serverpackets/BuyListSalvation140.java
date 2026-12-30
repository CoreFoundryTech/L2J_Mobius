package org.l2jmobius.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.buylist.Product;

public class BuyListSalvation140 implements IClientOutgoingPacket
{
	private final BuyList _src;
	private final int _inventorySlots;

	public BuyListSalvation140(BuyList src, PlayerInstance player)
	{
		_src = src;
		int cnt = 0;
		for (var it : player.getInventory().getItems())
		{
			if (!it.isQuestItem()) cnt++;
		}
		_inventorySlots = cnt;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final List<Product> valid = new ArrayList<>();
		for (Product p : _src.getProducts())
		{
			if ((p.getCount() > 0) || !p.hasLimitedStock())
			{
				valid.add(p);
			}
		}
		packet.writeC(0xFE);
		packet.writeH(0xB8);
		packet.writeD(0x00); // Type BUY
		packet.writeQ(_src.getMoney());
		packet.writeD(_src.getListId());
		packet.writeD(_inventorySlots);
		packet.writeH(valid.size());
		for (Product product : valid)
		{
			packet.writeC(0x00); // mask
			packet.writeD(0); // objId
			packet.writeD(product.getItemId());
			packet.writeC(0xFF);
			packet.writeQ(product.getCount() < 0 ? 0 : product.getCount());
			packet.writeC(product.getItem().getType2());
			packet.writeC(product.getItem().getType1());
			packet.writeH(0x00);
			packet.writeQ(product.getItem().getBodyPart());
			packet.writeC(product.getItem().getDefaultEnchantLevel());
			packet.writeC(0x01);
			packet.writeD(-1);
			packet.writeD(-9999);
			packet.writeC(0x01);
			packet.writeC(0x00);
			packet.writeC(0x00);
			if ((product.getItemId() >= 3960) && (product.getItemId() <= 4026))
			{
				packet.writeQ((long) (product.getPrice() * Config.RATE_SIEGE_GUARDS_PRICE * (1 + _src.getTaxRate())));
			}
			else
			{
				packet.writeQ((long) (product.getPrice() * (1 + _src.getTaxRate())));
			}
		}
		return true;
	}
}

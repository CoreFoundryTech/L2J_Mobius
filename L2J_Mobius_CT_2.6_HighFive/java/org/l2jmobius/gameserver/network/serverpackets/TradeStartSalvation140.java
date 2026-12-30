package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class TradeStartSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final PlayerInstance _player;
	private final PlayerInstance _partner;
	private final ItemInstance[] _items;

	public TradeStartSalvation140(int sendType, PlayerInstance player)
	{
		_sendType = sendType;
		_player = player;
		_partner = (player.getActiveTradeList() != null) ? player.getActiveTradeList().getPartner() : null;
		_items = (_partner != null) ? player.getInventory().getAvailableItems(true, player.isGM(), false) : new ItemInstance[0];
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_partner == null)
		{
			return false;
		}
		OutgoingPackets.TRADE_START.writeId(packet);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(_items.length);
			packet.writeD(_items.length);
			for (ItemInstance item : _items)
			{
				Salvation140ItemWriter.writeItem(packet, item);
			}
		}
		else
		{
			int mask = 0;
			if (_player.getFriendList().contains(_partner.getObjectId())) mask |= 0x01;
			if ((_player.getClanId() > 0) && (_player.getClanId() == _partner.getClanId())) mask |= 0x02;
			if ((_player.getAllyId() > 0) && (_player.getAllyId() == _partner.getAllyId())) mask |= 0x08;
			if (_partner.isGM()) mask |= 0x10;
			packet.writeD(_partner.getObjectId());
			packet.writeC(mask);
			if ((mask & 0x10) == 0)
			{
				packet.writeC(_partner.getLevel());
			}
		}
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.TradeItem;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class TradeOtherAddSalvation140 implements IClientOutgoingPacket
{
	private final int _sendType;
	private final TradeItem _item;

	public TradeOtherAddSalvation140(int sendType, TradeOtherAdd src)
	{
		_sendType = sendType;
		TradeItem it = null;
		try
		{
			Field f = TradeOtherAdd.class.getDeclaredField("_item");
			f.setAccessible(true);
			it = (TradeItem) f.get(src);
		}
		catch (Exception e) {}
		_item = it;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_item == null) return false;
		OutgoingPackets.TRADE_OTHER_ADD.writeId(packet);
		packet.writeC(_sendType);
		if (_sendType == 2)
		{
			packet.writeD(0x01);
		}
		packet.writeD(0x01);
		Salvation140ItemWriter.writeTradeItem(packet, _item);
		return true;
	}
}

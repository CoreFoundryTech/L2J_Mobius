package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.entity.Message;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;

public class ExReplyReceivedPostSalvation140 implements IClientOutgoingPacket
{
	private final Message _msg;
	private final ItemInstance[] _items;

	public ExReplyReceivedPostSalvation140(ExReplyReceivedPost src)
	{
		Message m = null; ItemInstance[] it = null;
		try
		{
			Field f1 = ExReplyReceivedPost.class.getDeclaredField("_msg"); f1.setAccessible(true); m = (Message) f1.get(src);
			Field f2 = ExReplyReceivedPost.class.getDeclaredField("_items"); f2.setAccessible(true); it = (ItemInstance[]) f2.get(src);
		}
		catch (Exception e) {}
		_msg = m; _items = it;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_msg == null) return false;
		packet.writeC(0xFE);
		packet.writeH(0xAC);
		packet.writeD(0x00); // regular mail
		packet.writeD(_msg.getId());
		packet.writeD(_msg.isLocked() ? 1 : 0);
		packet.writeD(0x00);
		packet.writeS(_msg.getSenderName());
		packet.writeS(_msg.getSubject());
		packet.writeS(_msg.getContent());
		if ((_items != null) && (_items.length > 0))
		{
			packet.writeD(_items.length);
			for (ItemInstance item : _items)
			{
				Salvation140ItemWriter.writeItem(packet, item);
				packet.writeD(item.getObjectId());
			}
		}
		else
		{
			packet.writeD(0x00);
		}
		packet.writeQ(_msg.getReqAdena());
		packet.writeD(_msg.hasAttachments() ? 1 : 0);
		packet.writeD(_msg.isReturned() ? 1 : 0);
		return true;
	}
}

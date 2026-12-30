package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.entity.Message;

public class ExShowSentPostListSalvation140 implements IClientOutgoingPacket
{
	private final List<Message> _outbox;

	@SuppressWarnings("unchecked")
	public ExShowSentPostListSalvation140(ExShowSentPostList src)
	{
		List<Message> l = null;
		try { Field f = ExShowSentPostList.class.getDeclaredField("_outbox"); f.setAccessible(true); l = (List<Message>) f.get(src); } catch (Exception e) {}
		_outbox = l;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xAD);
		packet.writeD((int) (System.currentTimeMillis() / 1000));
		if ((_outbox != null) && !_outbox.isEmpty())
		{
			packet.writeD(_outbox.size());
			for (Message msg : _outbox)
			{
				packet.writeD(msg.getId());
				packet.writeS(msg.getSubject());
				packet.writeS(msg.getReceiverName());
				packet.writeD(msg.isLocked() ? 0x01 : 0x00);
				packet.writeD(msg.getExpirationSeconds());
				packet.writeD(msg.isUnread() ? 0x01 : 0x00);
				packet.writeD(0x01);
				packet.writeD(msg.hasAttachments() ? 0x01 : 0x00);
				packet.writeD(0x00);
			}
		}
		else
		{
			packet.writeD(0x00);
		}
		return true;
	}
}

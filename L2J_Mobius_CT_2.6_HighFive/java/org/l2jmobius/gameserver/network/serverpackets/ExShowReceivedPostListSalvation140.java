package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.List;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.entity.Message;

public class ExShowReceivedPostListSalvation140 implements IClientOutgoingPacket
{
	private final List<Message> _inbox;

	@SuppressWarnings("unchecked")
	public ExShowReceivedPostListSalvation140(ExShowReceivedPostList src)
	{
		List<Message> l = null;
		try { Field f = ExShowReceivedPostList.class.getDeclaredField("_inbox"); f.setAccessible(true); l = (List<Message>) f.get(src); } catch (Exception e) {}
		_inbox = l;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xAB);
		packet.writeD((int) (System.currentTimeMillis() / 1000));
		if ((_inbox != null) && !_inbox.isEmpty())
		{
			packet.writeD(_inbox.size());
			for (Message msg : _inbox)
			{
				packet.writeD(0x00); // regular mail type
				packet.writeD(msg.getId());
				packet.writeS(msg.getSubject());
				packet.writeS(msg.getSenderName());
				packet.writeD(msg.isLocked() ? 0x01 : 0x00);
				packet.writeD(msg.getExpirationSeconds());
				packet.writeD(msg.isUnread() ? 0x01 : 0x00);
				packet.writeD(0x01);
				packet.writeD(msg.hasAttachments() ? 0x01 : 0x00);
				packet.writeD(msg.isReturned() ? 0x01 : 0x00);
				packet.writeD(0x00);
			}
		}
		else
		{
			packet.writeD(0x00);
		}
		packet.writeD(100); // MESSAGE_FEE
		packet.writeD(1000); // MESSAGE_FEE_PER_SLOT
		return true;
	}
}

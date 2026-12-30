package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExNoticePostArrivedSalvation140 implements IClientOutgoingPacket
{
	private final boolean _showAnim;

	public ExNoticePostArrivedSalvation140(ExNoticePostArrived src)
	{
		boolean anim = false;
		try { Field f = ExNoticePostArrived.class.getDeclaredField("_showAnim"); f.setAccessible(true); anim = f.getBoolean(src); } catch (Exception e) {}
		_showAnim = anim;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0xAA);
		packet.writeD(_showAnim ? 0x01 : 0x00);
		return true;
	}
}

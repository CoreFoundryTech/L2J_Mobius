package org.l2jmobius.gameserver.network.serverpackets;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;

public class Salvation140ExOpcodeRewriter implements IClientOutgoingPacket
{
	private final IClientOutgoingPacket _src;
	private final int _newSubOpcode;

	public Salvation140ExOpcodeRewriter(IClientOutgoingPacket src, int newSubOpcode)
	{
		_src = src;
		_newSubOpcode = newSubOpcode;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		final ByteBuf tmp = Unpooled.buffer(256);
		try
		{
			if (!_src.write(new PacketWriter(tmp)))
			{
				return false;
			}
			final int len = tmp.readableBytes();
			if (len < 3)
			{
				return false;
			}
			tmp.setByte(0, 0xFE);
			tmp.setShortLE(1, _newSubOpcode);
			final byte[] bytes = new byte[len];
			tmp.getBytes(0, bytes);
			packet.writeB(bytes);
			return true;
		}
		finally
		{
			tmp.release();
		}
	}

	@Override
	public void runImpl(PlayerInstance player)
	{
		_src.runImpl(player);
	}
}

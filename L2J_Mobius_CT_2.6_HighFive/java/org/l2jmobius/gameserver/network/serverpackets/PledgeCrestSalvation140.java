package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeCrestSalvation140 implements IClientOutgoingPacket
{
	private final int _crestId;
	private final byte[] _data;

	public PledgeCrestSalvation140(PledgeCrest src)
	{
		int cid = 0; byte[] d = null;
		try
		{
			Field f1 = PledgeCrest.class.getDeclaredField("_crestId"); f1.setAccessible(true); cid = f1.getInt(src);
			Field f2 = PledgeCrest.class.getDeclaredField("_data"); f2.setAccessible(true); d = (byte[]) f2.get(src);
		}
		catch (Exception e) {}
		_crestId = cid; _data = d;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PLEDGE_CREST.writeId(packet);
		packet.writeD(Config.SERVER_ID);
		packet.writeD(_crestId);
		if (_data != null)
		{
			packet.writeD(_data.length);
			packet.writeB(_data);
		}
		else
		{
			packet.writeD(0);
		}
		return true;
	}
}

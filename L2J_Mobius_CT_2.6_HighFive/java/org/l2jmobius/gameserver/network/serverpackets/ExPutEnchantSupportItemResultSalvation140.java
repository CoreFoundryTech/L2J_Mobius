package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExPutEnchantSupportItemResultSalvation140 implements IClientOutgoingPacket
{
	private final int _result;

	public ExPutEnchantSupportItemResultSalvation140(ExPutEnchantSupportItemResult src)
	{
		int r = 0;
		try { Field f = ExPutEnchantSupportItemResult.class.getDeclaredField("_result"); f.setAccessible(true); r = f.getInt(src); } catch (Exception e) {}
		_result = r;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x83);
		packet.writeD(_result);
		return true;
	}
}

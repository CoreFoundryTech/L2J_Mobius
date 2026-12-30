package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExPutEnchantTargetItemResultSalvation140 implements IClientOutgoingPacket
{
	private final int _result;

	public ExPutEnchantTargetItemResultSalvation140(ExPutEnchantTargetItemResult src)
	{
		int r = 0;
		try { Field f = ExPutEnchantTargetItemResult.class.getDeclaredField("_result"); f.setAccessible(true); r = f.getInt(src); } catch (Exception e) {}
		_result = r;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x82);
		packet.writeD(_result);
		return true;
	}
}

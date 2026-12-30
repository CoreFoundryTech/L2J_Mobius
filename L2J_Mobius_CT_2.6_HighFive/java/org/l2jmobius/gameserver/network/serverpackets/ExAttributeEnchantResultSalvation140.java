package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExAttributeEnchantResultSalvation140 implements IClientOutgoingPacket
{
	private final int _result;

	public ExAttributeEnchantResultSalvation140(ExAttributeEnchantResult src)
	{
		int r = 0;
		try { Field f = ExAttributeEnchantResult.class.getDeclaredField("_result"); f.setAccessible(true); r = f.getInt(src); } catch (Exception e) {}
		_result = r;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x62);
		packet.writeD(_result);
		packet.writeC(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(_result > 0 ? 1 : 0);
		packet.writeH(_result > 0 ? 0 : 1);
		return true;
	}
}

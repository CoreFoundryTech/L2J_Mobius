package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class EnchantResultSalvation140 implements IClientOutgoingPacket
{
	private final int _result;
	private final int _crystal;
	private final long _count;
	private final int _enchantLevel;

	public EnchantResultSalvation140(int result, int crystal, long count, int enchantLevel)
	{
		_result = result;
		_crystal = crystal;
		_count = count;
		_enchantLevel = enchantLevel;
	}

	public EnchantResultSalvation140(EnchantResult src)
	{
		int r = 0, c = 0, n = 0;
		try
		{
			Field f1 = EnchantResult.class.getDeclaredField("_result"); f1.setAccessible(true); r = f1.getInt(src);
			Field f2 = EnchantResult.class.getDeclaredField("_crystal"); f2.setAccessible(true); c = f2.getInt(src);
			Field f3 = EnchantResult.class.getDeclaredField("_count"); f3.setAccessible(true); n = f3.getInt(src);
		}
		catch (Exception e) {}
		_result = r; _crystal = c; _count = n; _enchantLevel = 0;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.ENCHANT_RESULT.writeId(packet);
		packet.writeD(_result);
		packet.writeD(_crystal);
		packet.writeQ(_count);
		packet.writeD(_enchantLevel);
		packet.writeH(0);
		packet.writeH(0);
		packet.writeH(0);
		return true;
	}
}

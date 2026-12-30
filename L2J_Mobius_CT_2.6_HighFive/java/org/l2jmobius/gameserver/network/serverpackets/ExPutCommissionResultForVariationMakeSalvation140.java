package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExPutCommissionResultForVariationMakeSalvation140 implements IClientOutgoingPacket
{
	private final int _gemstoneObjId, _itemId, _unk1, _unk2;
	private final long _gemstoneCount;

	public ExPutCommissionResultForVariationMakeSalvation140(ExPutCommissionResultForVariationMake src)
	{
		int go = 0, id = 0, u1 = 0, u2 = 1; long cnt = 0;
		try
		{
			Field f1 = ExPutCommissionResultForVariationMake.class.getDeclaredField("_gemstoneObjId"); f1.setAccessible(true); go = f1.getInt(src);
			Field f2 = ExPutCommissionResultForVariationMake.class.getDeclaredField("_itemId"); f2.setAccessible(true); id = f2.getInt(src);
			Field f3 = ExPutCommissionResultForVariationMake.class.getDeclaredField("_gemstoneCount"); f3.setAccessible(true); cnt = f3.getLong(src);
			Field f4 = ExPutCommissionResultForVariationMake.class.getDeclaredField("_unk1"); f4.setAccessible(true); u1 = f4.getInt(src);
			Field f5 = ExPutCommissionResultForVariationMake.class.getDeclaredField("_unk3"); f5.setAccessible(true); u2 = f5.getInt(src);
		}
		catch (Exception e) {}
		_gemstoneObjId = go; _itemId = id; _gemstoneCount = cnt; _unk1 = u1; _unk2 = u2;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x56);
		packet.writeD(_gemstoneObjId);
		packet.writeD(_itemId);
		packet.writeQ(_gemstoneCount);
		packet.writeQ(_unk1);
		packet.writeD(_unk2);
		return true;
	}
}

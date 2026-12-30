package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;

public class ExEnchantSkillInfoDetailSalvation140 implements IClientOutgoingPacket
{
	private final int _type, _skillid, _skilllvl, _chance, _sp, _bookId, _reqCount;

	public ExEnchantSkillInfoDetailSalvation140(ExEnchantSkillInfoDetail src)
	{
		int t = 0, id = 0, lvl = 1, ch = 0, sp = 0, bk = 0, rc = 0;
		try
		{
			Field f1 = ExEnchantSkillInfoDetail.class.getDeclaredField("_type"); f1.setAccessible(true); t = f1.getInt(src);
			Field f2 = ExEnchantSkillInfoDetail.class.getDeclaredField("_skillid"); f2.setAccessible(true); id = f2.getInt(src);
			Field f3 = ExEnchantSkillInfoDetail.class.getDeclaredField("_skilllvl"); f3.setAccessible(true); lvl = f3.getInt(src);
			Field f4 = ExEnchantSkillInfoDetail.class.getDeclaredField("_chance"); f4.setAccessible(true); ch = f4.getInt(src);
			Field f5 = ExEnchantSkillInfoDetail.class.getDeclaredField("_sp"); f5.setAccessible(true); sp = f5.getInt(src);
			Field f6 = ExEnchantSkillInfoDetail.class.getDeclaredField("bookId"); f6.setAccessible(true); bk = f6.getInt(src);
			Field f7 = ExEnchantSkillInfoDetail.class.getDeclaredField("reqCount"); f7.setAccessible(true); rc = f7.getInt(src);
		}
		catch (Exception e) {}
		_type = t; _skillid = id; _skilllvl = lvl; _chance = ch; _sp = sp; _bookId = bk; _reqCount = rc;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x5F);
		packet.writeD(_type);
		packet.writeD(_skillid);
		packet.writeH(_skilllvl % 100);
		packet.writeH(_skilllvl >= 100 ? (_skilllvl / 100) * 1000 + (_skilllvl % 100) : 0);
		packet.writeQ(_sp);
		packet.writeD(_chance);
		if (_bookId > 0 && _reqCount > 0)
		{
			packet.writeD(1);
			packet.writeD(_bookId);
			packet.writeD(_reqCount);
		}
		else
		{
			packet.writeD(0);
		}
		return true;
	}
}

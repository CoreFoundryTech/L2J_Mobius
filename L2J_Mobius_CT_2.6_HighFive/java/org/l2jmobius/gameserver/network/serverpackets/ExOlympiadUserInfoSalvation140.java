package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.olympiad.Participant;

public class ExOlympiadUserInfoSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;
	private final Participant _par;
	private final int _curHp, _maxHp, _curCp, _maxCp;

	public ExOlympiadUserInfoSalvation140(ExOlympiadUserInfo src)
	{
		PlayerInstance pl = null; Participant par = null;
		int ch = 0, mh = 0, cc = 0, mc = 0;
		try
		{
			Field f1 = ExOlympiadUserInfo.class.getDeclaredField("_player"); f1.setAccessible(true); pl = (PlayerInstance) f1.get(src);
			Field f2 = ExOlympiadUserInfo.class.getDeclaredField("_par"); f2.setAccessible(true); par = (Participant) f2.get(src);
			Field f3 = ExOlympiadUserInfo.class.getDeclaredField("_curHp"); f3.setAccessible(true); ch = f3.getInt(src);
			Field f4 = ExOlympiadUserInfo.class.getDeclaredField("_maxHp"); f4.setAccessible(true); mh = f4.getInt(src);
			Field f5 = ExOlympiadUserInfo.class.getDeclaredField("_curCp"); f5.setAccessible(true); cc = f5.getInt(src);
			Field f6 = ExOlympiadUserInfo.class.getDeclaredField("_maxCp"); f6.setAccessible(true); mc = f6.getInt(src);
		}
		catch (Exception e) {}
		_player = pl; _par = par; _curHp = ch; _maxHp = mh; _curCp = cc; _maxCp = mc;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x7B);
		if (_player != null)
		{
			packet.writeC(_player.getOlympiadSide());
			packet.writeD(_player.getObjectId());
			packet.writeS(_player.getName());
			packet.writeD(_player.getClassId().getId());
		}
		else if (_par != null)
		{
			packet.writeC(_par.getSide());
			packet.writeD(_par.getObjectId());
			packet.writeS(_par.getName());
			packet.writeD(_par.getBaseClass());
		}
		else
		{
			return false;
		}
		packet.writeD(_curHp);
		packet.writeD(_maxHp);
		packet.writeD(_curCp);
		packet.writeD(_maxCp);
		return true;
	}
}

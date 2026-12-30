package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class PledgeShowMemberListUpdateSalvation140 implements IClientOutgoingPacket
{
	private final String _name;
	private final int _level;
	private final int _classId;
	private final int _objectId;
	private final int _pledgeType;
	private final boolean _isOnline;

	public PledgeShowMemberListUpdateSalvation140(PledgeShowMemberListUpdate src)
	{
		String name = "";
		int lvl = 0, cls = 0, obj = 0, pt = 0;
		boolean online = false;
		try
		{
			Field f1 = PledgeShowMemberListUpdate.class.getDeclaredField("_name"); f1.setAccessible(true); name = (String) f1.get(src);
			Field f2 = PledgeShowMemberListUpdate.class.getDeclaredField("_level"); f2.setAccessible(true); lvl = f2.getInt(src);
			Field f3 = PledgeShowMemberListUpdate.class.getDeclaredField("_classId"); f3.setAccessible(true); cls = f3.getInt(src);
			Field f4 = PledgeShowMemberListUpdate.class.getDeclaredField("_objectId"); f4.setAccessible(true); obj = f4.getInt(src);
			Field f5 = PledgeShowMemberListUpdate.class.getDeclaredField("_pledgeType"); f5.setAccessible(true); pt = f5.getInt(src);
			Field f6 = PledgeShowMemberListUpdate.class.getDeclaredField("_isOnline"); f6.setAccessible(true); online = f6.getBoolean(src);
		}
		catch (Exception e) {}
		_name = name; _level = lvl; _classId = cls; _objectId = obj; _pledgeType = pt; _isOnline = online;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.PLEDGE_SHOW_MEMBER_LIST_UPDATE.writeId(packet);
		packet.writeS(_name);
		packet.writeD(_level);
		packet.writeD(_classId);
		packet.writeD(0);
		packet.writeD(0);
		packet.writeD(_objectId);
		packet.writeD(_pledgeType);
		packet.writeD(0);
		packet.writeC(_isOnline ? 1 : 0);
		return true;
	}
}

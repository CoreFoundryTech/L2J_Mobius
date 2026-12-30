package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.data.sql.impl.CharNameTable;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.ExIsCharNameCreatable;
import org.l2jmobius.gameserver.util.Util;

public class RequestCharacterNameCreatable implements IClientIncomingPacket
{
	public static final int CHARACTER_CREATE_FAILED = 1;
	public static final int NAME_ALREADY_EXISTS = 2;
	public static final int INVALID_LENGTH = 3;
	public static final int INVALID_NAME = 4;
	public static final int CANNOT_CREATE_SERVER = 5;

	private String _name;

	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		_name = packet.readS();
		return true;
	}

	@Override
	public void run(GameClient client)
	{
		int result;
		if ((_name == null) || (_name.length() < 1) || (_name.length() > 16))
		{
			result = INVALID_LENGTH;
		}
		else if (!Util.isAlphaNumeric(_name) || !Config.CHARNAME_TEMPLATE_PATTERN.matcher(_name).matches())
		{
			result = INVALID_NAME;
		}
		else if (CharNameTable.getInstance().getIdByName(_name) > 0)
		{
			result = NAME_ALREADY_EXISTS;
		}
		else
		{
			result = -1;
		}
		client.sendPacket(new ExIsCharNameCreatable(result));
	}
}

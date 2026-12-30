package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.serverpackets.Ex2ndPasswordCheckSalvation140;

public class RequestEx2ndPasswordCheckSalvation140 implements IClientIncomingPacket
{
	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		return true;
	}

	@Override
	public void run(GameClient client)
	{
		client.sendPacket(new Ex2ndPasswordCheckSalvation140(Ex2ndPasswordCheckSalvation140.PASSWORD_OK));
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Creature;

public class ExTeleportToLocationActivateSalvation140 implements IClientOutgoingPacket
{
	private final int _objectId;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _heading;

	public ExTeleportToLocationActivateSalvation140(Creature creature)
	{
		_objectId = creature.getObjectId();
		_x = creature.getX();
		_y = creature.getY();
		_z = creature.getZ();
		_heading = creature.getHeading();
	}

	public ExTeleportToLocationActivateSalvation140(TeleportToLocation src)
	{
		_objectId = src.getTargetObjId();
		_x = src.getX();
		_y = src.getY();
		_z = src.getZ();
		_heading = src.getHeading();
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x14A);
		packet.writeD(_objectId);
		packet.writeD(_x);
		packet.writeD(_y);
		packet.writeD(_z);
		packet.writeD(0);
		packet.writeD(_heading);
		packet.writeD(0);
		return true;
	}
}

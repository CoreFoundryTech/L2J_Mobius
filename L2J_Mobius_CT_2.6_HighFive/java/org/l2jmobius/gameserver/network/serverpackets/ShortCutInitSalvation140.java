package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Shortcut;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ShortCutInitSalvation140 implements IClientOutgoingPacket
{
	private final Shortcut[] _shortCuts;

	public ShortCutInitSalvation140(PlayerInstance player)
	{
		_shortCuts = player != null ? player.getAllShortCuts() : new Shortcut[0];
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.SHORT_CUT_INIT.writeId(packet);
		packet.writeD(_shortCuts.length);
		for (Shortcut sc : _shortCuts)
		{
			packet.writeD(sc.getType().ordinal());
			packet.writeD(sc.getSlot() + (sc.getPage() * 12));
			switch (sc.getType())
			{
				case ITEM:
				{
					packet.writeD(sc.getId());
					packet.writeD(0x01);
					packet.writeD(sc.getSharedReuseGroup());
					packet.writeD(0x00);
					packet.writeD(0x00);
					packet.writeQ(0x00);
					packet.writeD(0x00);
					break;
				}
				case SKILL:
				{
					packet.writeD(sc.getId());
					packet.writeH(sc.getLevel());
					packet.writeH(0x00); // subLevel
					packet.writeD(sc.getSharedReuseGroup());
					packet.writeC(0x00);
					packet.writeD(0x01);
					break;
				}
				default:
				{
					packet.writeD(sc.getId());
					packet.writeD(0x01);
					break;
				}
			}
		}
		return true;
	}
}

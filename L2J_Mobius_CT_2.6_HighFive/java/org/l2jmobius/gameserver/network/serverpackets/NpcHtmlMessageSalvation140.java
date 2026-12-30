package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class NpcHtmlMessageSalvation140 implements IClientOutgoingPacket
{
	private final NpcHtmlMessage _src;

	public NpcHtmlMessageSalvation140(NpcHtmlMessage src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.NPC_HTML_MESSAGE.writeId(packet);
		packet.writeD(_src.getNpcObjId());
		packet.writeS(_src.getHtml() != null ? _src.getHtml() : "");
		packet.writeD(_src.getItemId());
		packet.writeD(0x00);
		return true;
	}

	@Override
	public void runImpl(PlayerInstance player)
	{
		_src.runImpl(player);
	}
}

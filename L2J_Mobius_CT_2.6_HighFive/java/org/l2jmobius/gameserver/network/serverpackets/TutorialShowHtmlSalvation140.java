package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class TutorialShowHtmlSalvation140 implements IClientOutgoingPacket
{
	private final TutorialShowHtml _src;

	public TutorialShowHtmlSalvation140(TutorialShowHtml src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.TUTORIAL_SHOW_HTML.writeId(packet);
		packet.writeD(1); // NORMAL_WINDOW
		packet.writeS(_src.getHtml() != null ? _src.getHtml() : "");
		return true;
	}

	@Override
	public void runImpl(PlayerInstance player)
	{
		_src.runImpl(player);
	}
}

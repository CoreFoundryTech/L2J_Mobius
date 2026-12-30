package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import java.util.List;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.data.xml.impl.NpcData;
import org.l2jmobius.gameserver.enums.ChatType;
import org.l2jmobius.gameserver.model.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class NpcSaySalvation140 implements IClientOutgoingPacket
{
	private final int _objectId;
	private final ChatType _chatType;
	private final String _npcName;
	private final int _npcString;
	private final String _text;
	private final List<String> _parameters;

	@SuppressWarnings("unchecked")
	public NpcSaySalvation140(NpcSay src)
	{
		int objectId = 0;
		ChatType chatType = ChatType.GENERAL;
		int npcId = 0;
		int npcString = -1;
		String text = null;
		List<String> params = null;
		try
		{
			Field fObj = NpcSay.class.getDeclaredField("_objectId");
			fObj.setAccessible(true);
			objectId = fObj.getInt(src);

			Field fType = NpcSay.class.getDeclaredField("_textType");
			fType.setAccessible(true);
			ChatType orig = (ChatType) fType.get(src);
			chatType = (orig == ChatType.NPC_SHOUT || orig == ChatType.SHOUT) ? ChatType.SHOUT : ChatType.GENERAL;

			Field fNpc = NpcSay.class.getDeclaredField("_npcId");
			fNpc.setAccessible(true);
			npcId = fNpc.getInt(src);
			if (npcId >= 1000000)
			{
				npcId -= 1000000;
			}

			Field fStr = NpcSay.class.getDeclaredField("_npcString");
			fStr.setAccessible(true);
			npcString = fStr.getInt(src);

			Field fText = NpcSay.class.getDeclaredField("_text");
			fText.setAccessible(true);
			text = (String) fText.get(src);

			Field fParams = NpcSay.class.getDeclaredField("_parameters");
			fParams.setAccessible(true);
			params = (List<String>) fParams.get(src);
		}
		catch (Exception e)
		{
			// fallback
		}
		_objectId = objectId;
		_chatType = chatType;
		final NpcTemplate tpl = NpcData.getInstance().getTemplate(npcId);
		_npcName = (tpl != null && tpl.getName() != null && !tpl.getName().isEmpty()) ? tpl.getName() : "NPC";
		_npcString = npcString;
		_text = text;
		_parameters = params;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.SAY2.writeId(packet);
		packet.writeD(_objectId);
		packet.writeD(_chatType.getClientId());
		packet.writeS(_npcName);
		packet.writeD(_npcString);
		if (_npcString == -1)
		{
			packet.writeS(_text != null ? _text : "");
		}
		else if (_parameters != null)
		{
			for (String s : _parameters)
			{
				packet.writeS(s);
			}
		}
		return true;
	}
}

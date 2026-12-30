package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class SystemMessageSalvation140 implements IClientOutgoingPacket
{
	private final SystemMessage _src;

	public SystemMessageSalvation140(SystemMessage src)
	{
		_src = src;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.SYSTEM_MESSAGE.writeId(packet);
		packet.writeH(_src.getId());
		final SystemMessage.SMParam[] params = _src.getParams();
		int count = 0;
		if (params != null)
		{
			for (SystemMessage.SMParam p : params)
			{
				if (p != null)
				{
					count++;
				}
			}
		}
		packet.writeC(count);
		if (params != null)
		{
			for (SystemMessage.SMParam param : params)
			{
				if (param == null)
				{
					continue;
				}
				final byte type = param.getType();
				packet.writeC(type);
				switch (type)
				{
					case SystemMessage.TYPE_ELEMENT_NAME:
					{
						packet.writeC(param.getIntValue());
						break;
					}
					case SystemMessage.TYPE_CASTLE_NAME:
					case SystemMessage.TYPE_SYSTEM_STRING:
					case SystemMessage.TYPE_INSTANCE_NAME:
					{
						packet.writeH(param.getIntValue());
						break;
					}
					case SystemMessage.TYPE_ITEM_NAME:
					case SystemMessage.TYPE_INT_NUMBER:
					case SystemMessage.TYPE_NPC_NAME:
					case SystemMessage.TYPE_DOOR_NAME:
					{
						packet.writeD(param.getIntValue());
						break;
					}
					case SystemMessage.TYPE_LONG_NUMBER:
					{
						packet.writeQ(param.getLongValue());
						break;
					}
					case SystemMessage.TYPE_TEXT:
					case SystemMessage.TYPE_PLAYER_NAME:
					{
						packet.writeS(param.getStringValue());
						break;
					}
					case SystemMessage.TYPE_SKILL_NAME:
					{
						final int[] arr = param.getIntArrayValue();
						packet.writeD(arr[0]); // skill id
						packet.writeH(arr.length > 1 ? arr[1] : 1); // skill level
						packet.writeH(arr.length > 2 ? arr[2] : 0); // sub level
						break;
					}
					case SystemMessage.TYPE_ZONE_NAME:
					{
						final int[] arr = param.getIntArrayValue();
						packet.writeD(arr[0]);
						packet.writeD(arr[1]);
						packet.writeD(arr[2]);
						break;
					}
					default:
					{
						packet.writeD(param.getIntValue());
						break;
					}
				}
			}
		}
		return true;
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Macro;
import org.l2jmobius.gameserver.model.MacroCmd;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class SendMacroListSalvation140 implements IClientOutgoingPacket
{
	private final int _updateType; // 0=DELETE, 1=ADD/LIST, 2=MODIFY
	private final int _macroId;
	private final int _count;
	private final Macro _macro;

	public SendMacroListSalvation140(int updateType, int macroId, int count, Macro macro)
	{
		_updateType = updateType;
		_macroId = macroId;
		_count = count;
		_macro = macro;
	}

	public SendMacroListSalvation140(SendMacroList src)
	{
		int cnt = 0;
		Macro m = null;
		try
		{
			Field f1 = SendMacroList.class.getDeclaredField("_count");
			f1.setAccessible(true);
			cnt = f1.getInt(src);
			Field f2 = SendMacroList.class.getDeclaredField("_macro");
			f2.setAccessible(true);
			m = (Macro) f2.get(src);
		}
		catch (Exception e) {}
		_updateType = 0x01; // LIST
		_macroId = 0x00;
		_count = cnt;
		_macro = m;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.MACRO_LIST.writeId(packet);
		packet.writeC(_updateType);
		packet.writeD(_macroId);
		packet.writeC(_count);
		packet.writeC(_macro != null ? 1 : 0);
		if ((_macro != null) && (_updateType != 0x00))
		{
			packet.writeD(_macro.getId());
			packet.writeS(_macro.getName());
			packet.writeS(_macro.getDescr());
			packet.writeS(_macro.getAcronym());
			packet.writeD(_macro.getIcon());
			packet.writeC(_macro.getCommands().size());
			int i = 1;
			for (MacroCmd cmd : _macro.getCommands())
			{
				packet.writeC(i++);
				packet.writeC(cmd.getType().ordinal());
				packet.writeD(cmd.getD1());
				packet.writeC(cmd.getD2());
				packet.writeS(cmd.getCmd());
			}
		}
		return true;
	}
}

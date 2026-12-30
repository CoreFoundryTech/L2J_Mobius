package org.l2jmobius.gameserver.network.serverpackets;

import java.lang.reflect.Field;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.Shortcut;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class ShortCutRegisterSalvation140 implements IClientOutgoingPacket
{
	private final Shortcut _shortcut;

	public ShortCutRegisterSalvation140(ShortCutRegister src)
	{
		Shortcut sc = null;
		try { Field f = ShortCutRegister.class.getDeclaredField("_shortcut"); f.setAccessible(true); sc = (Shortcut) f.get(src); } catch (Exception e) {}
		_shortcut = sc;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		if (_shortcut == null) return false;
		OutgoingPackets.SHORT_CUT_REGISTER.writeId(packet);
		packet.writeD(_shortcut.getType().ordinal());
		packet.writeD(_shortcut.getSlot() + (_shortcut.getPage() * 12));
		switch (_shortcut.getType())
		{
			case ITEM:
			{
				packet.writeD(_shortcut.getId());
				packet.writeD(_shortcut.getCharacterType());
				packet.writeD(_shortcut.getSharedReuseGroup());
				packet.writeD(0x00);
				packet.writeD(0x00);
				packet.writeD(0x00);
				packet.writeD(0x00);
				break;
			}
			case SKILL:
			{
				packet.writeD(_shortcut.getId());
				packet.writeH(_shortcut.getLevel());
				packet.writeH(0x00);
				packet.writeD(_shortcut.getSharedReuseGroup());
				packet.writeC(0x00);
				packet.writeD(_shortcut.getCharacterType());
				packet.writeD(0x00);
				packet.writeD(0x00);
				break;
			}
			default:
			{
				packet.writeD(_shortcut.getId());
				packet.writeD(_shortcut.getCharacterType());
				break;
			}
		}
		return true;
	}
}

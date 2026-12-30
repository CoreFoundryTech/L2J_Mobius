package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.itemcontainer.Inventory;
import org.l2jmobius.gameserver.model.itemcontainer.PlayerInventory;

public class ExUserInfoEquipSlotSalvation140 implements IClientOutgoingPacket
{
	// 38 slots matching Salvation 140 InventorySlot enum (-1 = slot not in H5)
	private static final int[] SLOTS = {
		Inventory.PAPERDOLL_UNDER, Inventory.PAPERDOLL_REAR, Inventory.PAPERDOLL_LEAR,
		Inventory.PAPERDOLL_NECK, Inventory.PAPERDOLL_RFINGER, Inventory.PAPERDOLL_LFINGER,
		Inventory.PAPERDOLL_HEAD, Inventory.PAPERDOLL_RHAND, Inventory.PAPERDOLL_LHAND,
		Inventory.PAPERDOLL_GLOVES, Inventory.PAPERDOLL_CHEST, Inventory.PAPERDOLL_LEGS,
		Inventory.PAPERDOLL_FEET, Inventory.PAPERDOLL_CLOAK, Inventory.PAPERDOLL_RHAND,
		Inventory.PAPERDOLL_HAIR, Inventory.PAPERDOLL_HAIR2, Inventory.PAPERDOLL_RBRACELET,
		Inventory.PAPERDOLL_LBRACELET,
		-1, -1, -1, -1, -1, // AGATHION 1..5
		Inventory.PAPERDOLL_DECO1, Inventory.PAPERDOLL_DECO2, Inventory.PAPERDOLL_DECO3,
		Inventory.PAPERDOLL_DECO4, Inventory.PAPERDOLL_DECO5, Inventory.PAPERDOLL_DECO6,
		Inventory.PAPERDOLL_BELT,
		-1, -1, -1, -1, -1, -1, -1 // BROOCH + BROOCH_JEWEL 1..6
	};

	private final PlayerInstance _player;

	public ExUserInfoEquipSlotSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x156);
		packet.writeD(_player.getObjectId());
		packet.writeH(SLOTS.length);
		packet.writeB(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFC });
		final PlayerInventory inv = _player.getInventory();
		for (int slot : SLOTS)
		{
			packet.writeH(22);
			if (slot >= 0)
			{
				packet.writeD(inv.getPaperdollObjectId(slot));
				packet.writeD(inv.getPaperdollItemDisplayId(slot));
				packet.writeD(0);
				packet.writeD(0);
				packet.writeD(0);
			}
			else
			{
				packet.writeD(0);
				packet.writeD(0);
				packet.writeD(0);
				packet.writeD(0);
				packet.writeD(0);
			}
		}
		return true;
	}
}

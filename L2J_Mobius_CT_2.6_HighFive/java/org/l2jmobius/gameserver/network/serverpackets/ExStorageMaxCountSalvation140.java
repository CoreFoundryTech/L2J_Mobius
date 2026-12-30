package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.Config;
import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.stats.Stats;

public class ExStorageMaxCountSalvation140 implements IClientOutgoingPacket
{
	private final PlayerInstance _player;

	public ExStorageMaxCountSalvation140(PlayerInstance player)
	{
		_player = player;
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		packet.writeC(0xFE);
		packet.writeH(0x2F);
		packet.writeD(_player.getInventoryLimit());
		packet.writeD(_player.getWareHouseLimit());
		packet.writeD(Config.ALT_FREIGHT_SLOTS);
		packet.writeD(Config.WAREHOUSE_SLOTS_CLAN);
		packet.writeD(_player.getPrivateSellStoreLimit());
		packet.writeD(_player.getPrivateBuyStoreLimit());
		packet.writeD(_player.getDwarfRecipeLimit());
		packet.writeD(_player.getCommonRecipeLimit());
		packet.writeD((int) _player.getStat().calcStat(Stats.INV_LIM, 0, null, null));
		packet.writeD(Config.INVENTORY_MAXIMUM_QUEST_ITEMS);
		packet.writeD(40);
		packet.writeD(40);
		return true;
	}
}

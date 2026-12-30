package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.data.xml.impl.EnchantItemData;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.items.enchant.EnchantScroll;
import org.l2jmobius.gameserver.model.items.instance.ItemInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantScrollItemResultSalvation140;

public class RequestExAddEnchantScrollItemSalvation140 implements IClientIncomingPacket
{
	private int _scrollObjectId;
	private int _enchantObjectId;

	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		_scrollObjectId = packet.readD();
		_enchantObjectId = packet.readD();
		return true;
	}

	@Override
	public void run(GameClient client)
	{
		final PlayerInstance player = client.getPlayer();
		if (player == null)
		{
			return;
		}
		final ItemInstance item = player.getInventory().getItemByObjectId(_enchantObjectId);
		final ItemInstance scroll = player.getInventory().getItemByObjectId(_scrollObjectId);
		if ((item == null) || (scroll == null))
		{
			player.sendPacket(SystemMessageId.INAPPROPRIATE_ENCHANT_CONDITIONS);
			player.sendPacket(new ExPutEnchantScrollItemResultSalvation140(0));
			player.setActiveEnchantItemId(PlayerInstance.ID_NONE);
			player.setIsEnchanting(false);
			return;
		}
		final EnchantScroll scrollTemplate = EnchantItemData.getInstance().getEnchantScroll(scroll);
		if ((scrollTemplate == null) || !scrollTemplate.isValid(item, null))
		{
			player.sendPacket(SystemMessageId.DOES_NOT_FIT_STRENGTHENING_CONDITIONS_OF_THE_SCROLL);
			player.sendPacket(new ExPutEnchantScrollItemResultSalvation140(0));
			player.setActiveEnchantItemId(PlayerInstance.ID_NONE);
			player.setIsEnchanting(false);
			return;
		}
		player.setActiveEnchantItemId(_scrollObjectId);
		player.setIsEnchanting(true);
		player.setActiveEnchantTimestamp(System.currentTimeMillis());
		player.sendPacket(new ExPutEnchantScrollItemResultSalvation140(_scrollObjectId));
	}
}

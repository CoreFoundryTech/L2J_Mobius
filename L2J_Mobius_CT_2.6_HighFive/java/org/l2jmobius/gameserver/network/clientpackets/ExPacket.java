package org.l2jmobius.gameserver.network.clientpackets;

import org.l2jmobius.commons.network.IIncomingPacket;
import org.l2jmobius.commons.network.PacketReader;
import org.l2jmobius.gameserver.network.ConnectionState;
import org.l2jmobius.gameserver.network.ExIncomingPackets;
import org.l2jmobius.gameserver.network.GameClient;

public class ExPacket implements IClientIncomingPacket
{
	private ExIncomingPackets _exIncomingPacket;
	private IIncomingPacket<GameClient> _exPacket;

	private static int remapSalvation140(int op)
	{
		switch (op)
		{
			case 0x0032: return 0x0035; // REQUEST_EX_ENCHANT_ITEM_ATTRIBUTE
			case 0x0033: return 0x0036; // REQUEST_GOTO_LOBBY
			case 0x0035: return 0x0038; // MOVE_TO_LOCATION_AIR_SHIP
			case 0x0036: return 0x0039; // REQUEST_BID_ITEM_AUCTION
			case 0x0037: return 0x003A; // REQUEST_INFO_ITEM_AUCTION
			case 0x0038: return 0x003B; // REQUEST_EX_CHANGE_NAME
			case 0x0039: return 0x003C; // REQUEST_ALL_CASTLE_INFO
			case 0x003A: return 0x003D; // REQUEST_ALL_FORTRESS_INFO
			case 0x003B: return 0x003E; // REQUEST_ALL_AGIT_INGO
			case 0x003C: return 0x003F; // REQUEST_FORTRESS_SIEGE_INFO
			case 0x003D: return 0x0040; // REQUEST_GET_BOSS_RECORD
			case 0x003E: return 0x0041; // REQUEST_REFINE
			case 0x003F: return 0x0042; // REQUEST_CONFIRM_CANCEL_ITEM
			case 0x0040: return 0x0043; // REQUEST_REFINE_CANCEL
			case 0x0041: return 0x0044; // REQUEST_EX_MAGIC_SKILL_USE_GROUND
			case 0x0042: return 0x0045; // REQUEST_DUEL_SURRENDER
			case 0x0043: return 0x0046; // REQUEST_EX_ENCHANT_SKILL_INFO_DETAIL
			case 0x0045: return 0x0048; // REQUEST_FORTRESS_MAP_INFO
			case 0x0047: return 0x0049; // SET_PRIVATE_STORE_WHOLE_MSG
			case 0x0048: return 0x004B; // REQUEST_DISPEL
			case 0x0049: return 0x004C; // REQUEST_EX_TRY_TO_PUT_ENCHANT_TARGET_ITEM
			case 0x004A: return 0x004D; // REQUEST_EX_TRY_TO_PUT_ENCHANT_SUPPORT_ITEM
			case 0x004B: return 0x004E; // REQUEST_EX_CANCEL_ENCHANT_ITEM
			case 0x004C: return 0x004F; // REQUEST_CHANGE_NICKNAME_COLOR
			case 0x004D: return 0x0050; // REQUEST_RESET_NICKNAME
			case 0x004E: return 0x0051; // EX_BOOKMARK_PACKET
			case 0x004F: return 0x0052; // REQUEST_WITHDRAW_PREMIUM_ITEM
			case 0x0050: return 0x0053; // REQUEST_EX_JUMP
			case 0x0051: return 0x0054; // REQUEST_EX_START_SHOW_CRATAE_CUBE_RANK
			case 0x0052: return 0x0055; // REQUEST_EX_STOP_SHOW_CRATAE_CUBE_RANK
			case 0x0053: return 0x0056; // NOTIFY_START_MINI_GAME
			case 0x0054: return 0x0057; // REQUEST_EX_JOIN_DOMINION_WAR
			case 0x0055: return 0x0058; // REQUEST_EX_DOMINION_INFO
			case 0x0056: return 0x0059; // REQUEST_EX_CLEFT_ENTER
			case 0x0057: return 0x005A; // REQUEST_EX_CUBE_GAME_CHANGE_TEAM
			case 0x0058: return 0x005B; // END_SCENE_PLAYER
			case 0x0059: return 0x005C; // REQUEST_EX_CUBE_GAME_READY_ANSWER
			case 0x005A: return 0x005D; // REQUEST_EX_LIST_MPCC_WAITING
			case 0x005B: return 0x005E; // REQUEST_EX_MANAGE_MPCC_ROOM
			case 0x005C: return 0x005F; // REQUEST_EX_JOIN_MPCC_ROOM
			case 0x005D: return 0x0060; // REQUEST_EX_OUST_FROM_MPCC_ROOM
			case 0x005E: return 0x0061; // REQUEST_EX_DISMISS_MPCC_ROOM
			case 0x005F: return 0x0062; // REQUEST_EX_WITHDRAW_MPCC_ROOM
			case 0x0060: return 0x0063; // REQUEST_SEED_PHASE
			case 0x0061: return 0x0064; // REQUEST_EX_MPCC_PARTYMASTER_LIST
			case 0x0062: return 0x0065; // REQUEST_POST_ITEM_LIST
			case 0x0063: return 0x0066; // REQUEST_SEND_POST
			case 0x0064: return 0x0067; // REQUEST_RECEIVED_POST_LIST
			case 0x0065: return 0x0068; // REQUEST_DELETE_RECEIVED_POST
			case 0x0066: return 0x0069; // REQUEST_RECEIVED_POST
			case 0x0067: return 0x006A; // REQUEST_POST_ATTACHMENT
			case 0x0068: return 0x006B; // REQUEST_REJECT_POST_ATTACHMENT
			case 0x0069: return 0x006C; // REQUEST_SENT_POST_LIST
			case 0x006A: return 0x006D; // REQUEST_DELETE_SENT_POST
			case 0x006B: return 0x006E; // REQUEST_SENT_POST
			case 0x0072: return 0x0075; // REQUEST_REFUND_ITEM
			case 0x0073: return 0x0076; // REQUEST_BUI_SELL_UI_CLOSE
			case 0x0075: return 0x0078; // REQUEST_PARTY_LOOT_MODIFICATION
			case 0x0076: return 0x0079; // ANSWER_PARTY_LOOT_MODIFICATION
			case 0x0077: return 0x007A; // ANSWER_COUPLE_ACTION
			case 0x007A: return 0x007D; // REQUEST_ADD_EXPAND_QUEST_ALARM
			case 0x0085: return 0x0088; // REQUEST_EX_OLYMPIAD_MATCH_LIST_REFRESH
			default: return op;
		}
	}

	@Override
	public boolean read(GameClient client, PacketReader packet)
	{
		int exPacketId = packet.readH() & 0xFFFF;
		if (client.isSalvation140Client())
		{
			if (exPacketId == 0x00E3)
			{
				_exPacket = new RequestExAddEnchantScrollItemSalvation140();
				return _exPacket.read(client, packet);
			}
			if (exPacketId == 0x00E4)
			{
				_exPacket = new RequestExRemoveEnchantSupportItemSalvation140();
				return _exPacket.read(client, packet);
			}
			if (exPacketId == 0x0106)
			{
				_exPacket = new RequestVipAttendanceItemListSalvation140();
				return _exPacket.read(client, packet);
			}
			if (exPacketId == 0x0107)
			{
				_exPacket = new RequestVipAttendanceCheckSalvation140();
				return _exPacket.read(client, packet);
			}
			if (exPacketId == 0x011E)
			{
				_exPacket = new RequestTodoListSalvation140();
				return _exPacket.read(client, packet);
			}
			if (exPacketId == 0x0120)
			{
				_exPacket = new RequestOneDayRewardReceiveSalvation140();
				return _exPacket.read(client, packet);
			}
			exPacketId = remapSalvation140(exPacketId);
		}
		if ((exPacketId < 0) || (exPacketId >= ExIncomingPackets.PACKET_ARRAY.length))
		{
			return false;
		}
		_exIncomingPacket = ExIncomingPackets.PACKET_ARRAY[exPacketId];
		if (_exIncomingPacket == null)
		{
			return false;
		}
		_exPacket = _exIncomingPacket.newIncomingPacket();
		return (_exPacket != null) && _exPacket.read(client, packet);
	}

	@Override
	public void run(GameClient client) throws Exception
	{
		if (_exIncomingPacket == null)
		{
			if (client.getConnectionState() != ConnectionState.IN_GAME)
			{
				return;
			}
			_exPacket.run(client);
			return;
		}
		if (!_exIncomingPacket.getConnectionStates().contains(client.getConnectionState()))
		{
			return;
		}
		_exPacket.run(client);
	}
}

package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.PacketWriter;
import org.l2jmobius.gameserver.model.actor.Npc;
import org.l2jmobius.gameserver.model.actor.instance.GuardInstance;
import org.l2jmobius.gameserver.network.OutgoingPackets;

public class NpcInfoSalvation140 implements IClientOutgoingPacket
{
	private static final byte[] FLAG_ARRAY = { (byte) 0x80, 0x40, 0x20, 0x10, 0x08, 0x04, 0x02, 0x01 };
	private final Npc _npc;

	public NpcInfoSalvation140(Npc npc)
	{
		_npc = npc;
	}

	private static void setBit(byte[] masks, int bit)
	{
		masks[bit >> 3] |= FLAG_ARRAY[bit & 7];
	}

	@Override
	public boolean write(PacketWriter packet)
	{
		OutgoingPackets.NPC_INFO.writeId(packet);

		final byte[] masks = new byte[] { 0x00, 0x0C, 0x0C, 0x00, 0x00 };
		// Core bits: ID(0x00), ATTACKABLE(0x01), UNKNOWN1(0x02), NAME(0x03), POSITION(0x04), HEADING(0x05),
		// ATK_CAST_SPEED(0x07), SPEED_MULTIPLIER(0x08), ALIVE(0x0A), RUNNING(0x0B),
		// CURRENT_HP(0x18), CURRENT_MP(0x19), MAX_HP(0x1A), MAX_MP(0x1B), TITLE(0x1E), VISUAL_STATE(0x25)
		final String title = _npc.getTitle() != null ? _npc.getTitle() : "";
		final String name = _npc.getName() != null ? _npc.getName() : "";

		setBit(masks, 0x00); // ID (4)
		setBit(masks, 0x01); // ATTACKABLE (1) [init]
		setBit(masks, 0x02); // UNKNOWN1 (4) [init]
		setBit(masks, 0x03); // NAME (2 + len*2) [block]
		setBit(masks, 0x04); // POSITION (12)
		setBit(masks, 0x05); // HEADING (4)
		setBit(masks, 0x07); // ATK_CAST_SPEED (8)
		setBit(masks, 0x08); // SPEED_MULTIPLIER (8)
		setBit(masks, 0x0A); // ALIVE (1)
		setBit(masks, 0x0B); // RUNNING (1)
		setBit(masks, 0x18); // CURRENT_HP (4)
		setBit(masks, 0x19); // CURRENT_MP (4)
		setBit(masks, 0x1A); // MAX_HP (4)
		setBit(masks, 0x1B); // MAX_MP (4)
		setBit(masks, 0x1E); // TITLE (2 + len*2) [init]
		setBit(masks, 0x25); // VISUAL_STATE (1)

		final int initSize = 1 + 4 + 2 + (title.length() * 2);
		final int blockSize = 4 + 12 + 4 + 8 + 8 + 1 + 1 + 4 + 4 + 4 + 4 + (2 + name.length() * 2) + 1;

		int statusMask = 0;
		if (_npc.isInCombat()) statusMask |= 0x01;
		if (_npc.isDead()) statusMask |= 0x02;
		if (_npc.isTargetable()) statusMask |= 0x04;
		if (_npc.isShowName()) statusMask |= 0x08;

		packet.writeD(_npc.getObjectId());
		packet.writeC(_npc.isShowSummonAnimation() ? 0x02 : 0x00);
		packet.writeH(37);
		packet.writeB(masks);

		// Block 1 (init)
		packet.writeC(initSize);
		packet.writeC(_npc.isAttackable() && !(_npc instanceof GuardInstance) ? 0x01 : 0x00);
		packet.writeD(0x00);
		packet.writeS(title);

		// Block 2
		packet.writeH(blockSize);
		packet.writeD(Salvation140NpcDisplayMap.resolve(_npc.getTemplate().getDisplayId()) + 1000000);
		packet.writeD(_npc.getX());
		packet.writeD(_npc.getY());
		packet.writeD(_npc.getZ());
		packet.writeD(_npc.getHeading());
		packet.writeD((int) _npc.getPAtkSpd());
		packet.writeD(_npc.getMAtkSpd());
		packet.writeE((float) _npc.getStat().getMovementSpeedMultiplier());
		packet.writeE((float) _npc.getStat().getAttackSpeedMultiplier());
		packet.writeC(_npc.isDead() ? 0x00 : 0x01);
		packet.writeC(_npc.isRunning() ? 0x01 : 0x00);
		packet.writeD((int) _npc.getCurrentHp());
		packet.writeD((int) _npc.getCurrentMp());
		packet.writeD(_npc.getMaxHp());
		packet.writeD(_npc.getMaxMp());
		packet.writeS(name);
		packet.writeC(statusMask);
		return true;
	}
}

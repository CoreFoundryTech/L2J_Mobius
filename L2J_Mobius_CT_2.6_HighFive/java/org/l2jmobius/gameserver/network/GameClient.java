/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.Config;
import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.network.ChannelInboundHandler;
import org.l2jmobius.commons.network.ICrypt;
import org.l2jmobius.commons.network.IIncomingPacket;
import org.l2jmobius.gameserver.LoginServerThread;
import org.l2jmobius.gameserver.LoginServerThread.SessionKey;
import org.l2jmobius.gameserver.data.sql.impl.CharNameTable;
import org.l2jmobius.gameserver.data.sql.impl.ClanTable;
import org.l2jmobius.gameserver.data.xml.impl.SecondaryAuthData;
import org.l2jmobius.gameserver.idfactory.IdFactory;
import org.l2jmobius.gameserver.model.CharSelectInfoPackage;
import org.l2jmobius.gameserver.model.World;
import org.l2jmobius.gameserver.model.actor.instance.PlayerInstance;
import org.l2jmobius.gameserver.model.clan.Clan;
import org.l2jmobius.gameserver.network.serverpackets.AbstractNpcInfo.NpcInfo;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.IClientOutgoingPacket;
import org.l2jmobius.gameserver.network.serverpackets.LeaveWorld;
import org.l2jmobius.gameserver.network.serverpackets.RestartResponse;
import org.l2jmobius.gameserver.network.serverpackets.TeleportToLocation;
import org.l2jmobius.gameserver.network.serverpackets.AbnormalStatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.AbnormalStatusUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.AbstractInventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.Attack;
import org.l2jmobius.gameserver.network.serverpackets.AttackSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.CharInfo;
import org.l2jmobius.gameserver.network.serverpackets.CharInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.Die;
import org.l2jmobius.gameserver.network.serverpackets.DieSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.DropItem;
import org.l2jmobius.gameserver.network.serverpackets.DropItemSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.GetItem;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillLaunched;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillLaunchedSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUseSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.MoveToPawn;
import org.l2jmobius.gameserver.network.serverpackets.Revive;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.SocialActionSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.SpawnItem;
import org.l2jmobius.gameserver.network.serverpackets.SpawnItemSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.StatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.StatusUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExTeleportToLocationActivateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.TeleportToLocationSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.CharCreateFail;
import org.l2jmobius.gameserver.network.serverpackets.CharCreateOk;
import org.l2jmobius.gameserver.network.serverpackets.CharSelected;
import org.l2jmobius.gameserver.network.serverpackets.CharSelectionInfo;
import org.l2jmobius.gameserver.network.serverpackets.ClientSetTime;
import org.l2jmobius.gameserver.network.serverpackets.Ex2ndPasswordCheckSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExIsCharNameCreatable;
import org.l2jmobius.gameserver.network.serverpackets.KeyPacket;
import org.l2jmobius.gameserver.network.serverpackets.LeaveWorld;
import org.l2jmobius.gameserver.network.serverpackets.LoginFail;
import org.l2jmobius.gameserver.network.serverpackets.LoginResult;
import org.l2jmobius.gameserver.network.serverpackets.MoveToLocation;
import org.l2jmobius.gameserver.network.serverpackets.NewCharacterSuccess;
import org.l2jmobius.gameserver.network.serverpackets.ServerClose;
import org.l2jmobius.gameserver.network.serverpackets.StopMove;
import org.l2jmobius.gameserver.network.serverpackets.SunRise;
import org.l2jmobius.gameserver.network.serverpackets.SunSet;
import org.l2jmobius.gameserver.network.serverpackets.UserInfo;
import org.l2jmobius.gameserver.network.serverpackets.CreatureSay;
import org.l2jmobius.gameserver.network.serverpackets.DeleteObject;
import org.l2jmobius.gameserver.network.serverpackets.ItemList;
import org.l2jmobius.gameserver.network.serverpackets.ItemListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExBasicActionList;
import org.l2jmobius.gameserver.network.serverpackets.ExBasicActionListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExConnectedTimeAndGettableRewardSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExConfirmVipAttendanceCheckSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOneDayReceiveRewardListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExVipAttendanceItemListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExUISetting;
import org.l2jmobius.gameserver.network.serverpackets.ExUISettingSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.NpcSaySalvation140;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessageSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.AskJoinParty;
import org.l2jmobius.gameserver.network.serverpackets.ChairSit;
import org.l2jmobius.gameserver.network.serverpackets.ChangeMoveType;
import org.l2jmobius.gameserver.network.serverpackets.ChangeWaitType;
import org.l2jmobius.gameserver.network.serverpackets.EtcStatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.EtcStatusUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExRotation;
import org.l2jmobius.gameserver.network.serverpackets.ExRotationSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExSetCompassZoneCode;
import org.l2jmobius.gameserver.network.serverpackets.FriendList;
import org.l2jmobius.gameserver.network.serverpackets.FriendListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.HennaInfo;
import org.l2jmobius.gameserver.network.serverpackets.HennaInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.JoinParty;
import org.l2jmobius.gameserver.network.serverpackets.MultiSellList;
import org.l2jmobius.gameserver.network.serverpackets.MultiSellListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PartyMemberPosition;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowAdd;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowAddSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowAll;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowAllSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowDelete;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowDeleteAll;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PartySmallWindowUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PartySpelled;
import org.l2jmobius.gameserver.network.serverpackets.PartySpelledSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PetDelete;
import org.l2jmobius.gameserver.network.serverpackets.PetInfo;
import org.l2jmobius.gameserver.network.serverpackets.PetInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PetItemList;
import org.l2jmobius.gameserver.network.serverpackets.PetItemListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PetStatusUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PetStatusUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeCrest;
import org.l2jmobius.gameserver.network.serverpackets.PledgeCrestSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowInfoUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListAdd;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListAll;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListAllSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListDelete;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListDeleteAll;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdate;
import org.l2jmobius.gameserver.network.serverpackets.PledgeShowMemberListUpdateSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeSkillList;
import org.l2jmobius.gameserver.network.serverpackets.PledgeSkillListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeStatusChanged;
import org.l2jmobius.gameserver.network.serverpackets.PledgeStatusChangedSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.TutorialCloseHtml;
import org.l2jmobius.gameserver.network.serverpackets.ChooseInventoryItem;
import org.l2jmobius.gameserver.network.serverpackets.EnchantResult;
import org.l2jmobius.gameserver.network.serverpackets.EnchantResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMode;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadModeSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadSpelledInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadSpelledInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadUserInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantSupportItemResult;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantSupportItemResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantTargetItemResult;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantScrollItemResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExPutEnchantTargetItemResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExRemoveEnchantSupportItemResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreMsgSell;
import org.l2jmobius.gameserver.network.serverpackets.SiegeAttackerList;
import org.l2jmobius.gameserver.network.serverpackets.SiegeDefenderList;
import org.l2jmobius.gameserver.network.serverpackets.SiegeInfo;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillDone;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillList;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExAutoSoulShot;
import org.l2jmobius.gameserver.network.serverpackets.ExAutoSoulShotSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExNoticePostArrived;
import org.l2jmobius.gameserver.network.serverpackets.ExNoticePostArrivedSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PledgeInfo;
import org.l2jmobius.gameserver.network.serverpackets.PledgeInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListBuySalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListSell;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreListSellSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListBuy;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListBuySalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListSell;
import org.l2jmobius.gameserver.network.serverpackets.PrivateStoreManageListSellSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.RecipeBookItemList;
import org.l2jmobius.gameserver.network.serverpackets.RecipeItemMakeInfo;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopManageList;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopMsg;
import org.l2jmobius.gameserver.network.serverpackets.RecipeShopSellList;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillInfo;
import org.l2jmobius.gameserver.network.serverpackets.AcquireSkillInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.AllyCrest;
import org.l2jmobius.gameserver.network.serverpackets.AllyCrestSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExAttributeEnchantResult;
import org.l2jmobius.gameserver.network.serverpackets.ExAttributeEnchantResultSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExBaseAttributeCancelResult;
import org.l2jmobius.gameserver.network.serverpackets.ExChangePostState;
import org.l2jmobius.gameserver.network.serverpackets.ExChooseInventoryAttributeItem;
import org.l2jmobius.gameserver.network.serverpackets.ExChooseInventoryAttributeItemSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelAskStart;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelReady;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelStart;
import org.l2jmobius.gameserver.network.serverpackets.ExDuelUpdateUserInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillInfoDetail;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillInfoDetailSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillList;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExEnchantSkillResult;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingHpRegen;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingStart;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingStartCombat;
import org.l2jmobius.gameserver.network.serverpackets.ExFishingStartSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExGetBookMarkInfoPacket;
import org.l2jmobius.gameserver.network.serverpackets.ExHeroList;
import org.l2jmobius.gameserver.network.serverpackets.ExHeroListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExListPartyMatchingWaitingRoom;
import org.l2jmobius.gameserver.network.serverpackets.ExNoticePostSent;
import org.l2jmobius.gameserver.network.serverpackets.ExOlympiadMatchList;
import org.l2jmobius.gameserver.network.serverpackets.ExPartyRoomMember;
import org.l2jmobius.gameserver.network.serverpackets.ExPutCommissionResultForVariationMake;
import org.l2jmobius.gameserver.network.serverpackets.ExPutCommissionResultForVariationMakeSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExPutIntensiveResultForVariationMake;
import org.l2jmobius.gameserver.network.serverpackets.ExPutItemResultForVariationCancel;
import org.l2jmobius.gameserver.network.serverpackets.ExPutItemResultForVariationMake;
import org.l2jmobius.gameserver.network.serverpackets.ExQuestNpcLogList;
import org.l2jmobius.gameserver.network.serverpackets.ExReplyPostItemList;
import org.l2jmobius.gameserver.network.serverpackets.ExReplyPostItemListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExReplyReceivedPost;
import org.l2jmobius.gameserver.network.serverpackets.ExReplyReceivedPostSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExReplySentPost;
import org.l2jmobius.gameserver.network.serverpackets.ExReplySentPostSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExShowBaseAttributeCancelWindow;
import org.l2jmobius.gameserver.network.serverpackets.ExShowManorDefaultInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowReceivedPostList;
import org.l2jmobius.gameserver.network.serverpackets.ExShowReceivedPostListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExShowSentPostList;
import org.l2jmobius.gameserver.network.serverpackets.ExShowSentPostListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExShowVariationCancelWindow;
import org.l2jmobius.gameserver.network.serverpackets.ExShowVariationMakeWindow;
import org.l2jmobius.gameserver.network.serverpackets.ExVariationCancelResult;
import org.l2jmobius.gameserver.network.serverpackets.ExVariationResult;
import org.l2jmobius.gameserver.network.serverpackets.PartyMatchDetail;
import org.l2jmobius.gameserver.network.serverpackets.PledgeReceivePowerInfo;
import org.l2jmobius.gameserver.network.serverpackets.PledgeReceiveSubPledgeCreated;
import org.l2jmobius.gameserver.network.serverpackets.PledgeReceiveWarList;
import org.l2jmobius.gameserver.network.serverpackets.PledgeReceiveWarListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.Salvation140ExOpcodeRewriter;
import org.l2jmobius.gameserver.network.serverpackets.ExAirShipInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExAirShipTeleportList;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameAddPlayer;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameChangePoints;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameChangeTeam;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameChangeTimeToStart;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameCloseUI;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameEndSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameExtendedChangePoints;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameRemovePlayer;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameRequestReady;
import org.l2jmobius.gameserver.network.serverpackets.ExCubeGameTeamList;
import org.l2jmobius.gameserver.network.serverpackets.ExDominionWarEnd;
import org.l2jmobius.gameserver.network.serverpackets.ExDominionWarStart;
import org.l2jmobius.gameserver.network.serverpackets.ExGetOffAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExGetOnAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExMoveToLocationAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExMoveToLocationInAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExShowAgitInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowCastleInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowCastleInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExShowDominionRegistry;
import org.l2jmobius.gameserver.network.serverpackets.ExShowFortressInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowFortressMapInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowFortressSiegeInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExShowTerritory;
import org.l2jmobius.gameserver.network.serverpackets.ExStopMoveAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExStopMoveInAirShip;
import org.l2jmobius.gameserver.network.serverpackets.ExValidateLocationInAirShip;
import org.l2jmobius.gameserver.network.serverpackets.GetOffVehicle;
import org.l2jmobius.gameserver.network.serverpackets.GetOnVehicle;
import org.l2jmobius.gameserver.network.serverpackets.MoveToLocationInVehicle;
import org.l2jmobius.gameserver.network.serverpackets.StopMoveInVehicle;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocationInVehicle;
import org.l2jmobius.gameserver.network.serverpackets.VehicleCheckLocation;
import org.l2jmobius.gameserver.network.serverpackets.VehicleDeparture;
import org.l2jmobius.gameserver.network.serverpackets.VehicleInfo;
import org.l2jmobius.gameserver.network.serverpackets.VehicleStarted;
import org.l2jmobius.gameserver.network.serverpackets.QuestList;
import org.l2jmobius.gameserver.network.serverpackets.SendMacroList;
import org.l2jmobius.gameserver.network.serverpackets.SendMacroListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.SendTradeRequest;
import org.l2jmobius.gameserver.network.serverpackets.SkillCoolTime;
import org.l2jmobius.gameserver.network.serverpackets.StaticObject;
import org.l2jmobius.gameserver.network.serverpackets.TradeDone;
import org.l2jmobius.gameserver.network.serverpackets.TradeOtherAdd;
import org.l2jmobius.gameserver.network.serverpackets.TradeOtherAddSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.TradeOwnAdd;
import org.l2jmobius.gameserver.network.serverpackets.TradeOwnAddSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.TradeStart;
import org.l2jmobius.gameserver.network.serverpackets.TradeStartSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtmlSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseDepositList;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseDepositListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseWithdrawalList;
import org.l2jmobius.gameserver.network.serverpackets.WareHouseWithdrawalListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.network.serverpackets.ShowMiniMap;
import org.l2jmobius.gameserver.network.serverpackets.SkillList;
import org.l2jmobius.gameserver.network.serverpackets.SkillListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.AbstractNpcInfo;
import org.l2jmobius.gameserver.network.serverpackets.MyTargetSelected;
import org.l2jmobius.gameserver.network.serverpackets.MyTargetSelectedSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessageSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.NpcInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ShortCutInit;
import org.l2jmobius.gameserver.network.serverpackets.ShortCutInitSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ShortCutRegisterSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ShortCutRegister;
import org.l2jmobius.gameserver.network.serverpackets.ConfirmDlg;
import org.l2jmobius.gameserver.network.serverpackets.TargetSelected;
import org.l2jmobius.gameserver.network.serverpackets.TargetUnselected;
import org.l2jmobius.gameserver.network.serverpackets.ExQuestItemList;
import org.l2jmobius.gameserver.network.serverpackets.ExQuestItemListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.ExStorageMaxCount;
import org.l2jmobius.gameserver.network.serverpackets.BuyList;
import org.l2jmobius.gameserver.network.serverpackets.BuyListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExAdenaInvenCountSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExBuySellList;
import org.l2jmobius.gameserver.network.serverpackets.ExBuySellListSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExStorageMaxCountSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoEquipSlotSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoInvenWeightSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;
import org.l2jmobius.gameserver.network.serverpackets.ShowBoard;
import org.l2jmobius.gameserver.network.serverpackets.UserInfoSalvation140;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.security.SecondaryPasswordAuth;
import org.l2jmobius.gameserver.util.FloodProtectors;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

/**
 * Represents a client connected on Game Server.
 * @author KenM
 */
public class GameClient extends ChannelInboundHandler<GameClient>
{
	protected static final Logger LOGGER = Logger.getLogger(GameClient.class.getName());
	protected static final Logger LOGGER_ACCOUNTING = Logger.getLogger("accounting");
	
	private final int _objectId;
	
	// Info
	private InetAddress _addr;
	private Channel _channel;
	private String _accountName;
	private SessionKey _sessionId;
	private PlayerInstance _player;
	private final ReentrantLock _playerLock = new ReentrantLock();
	private SecondaryPasswordAuth _secondaryAuth;
	
	private boolean _isAuthedGG;
	private CharSelectInfoPackage[] _charSlotMapping = null;
	
	// flood protectors
	private final FloodProtectors _floodProtectors = new FloodProtectors(this);
	
	// Crypt
	private final Crypt _crypt;
	
	private volatile boolean _isDetached = false;
	
	private boolean _protocol;
	private int _protocolVersion;
	private ClientProtocolProfile _protocolProfile = ClientProtocolProfile.HIGH_FIVE;
	private static final Set<String> SALVATION140_SKIPPED_LOGGED = ConcurrentHashMap.newKeySet();
	
	private int[][] trace;
	
	public GameClient()
	{
		_objectId = IdFactory.getInstance().getNextId();
		_crypt = new Crypt(this);
	}
	
	public int getObjectId()
	{
		return _objectId;
	}
	
	@Override
	public void channelActive(ChannelHandlerContext ctx)
	{
		super.channelActive(ctx);
		
		setConnectionState(ConnectionState.CONNECTED);
		final InetSocketAddress address = (InetSocketAddress) ctx.channel().remoteAddress();
		_addr = address.getAddress();
		_channel = ctx.channel();
		LOGGER_ACCOUNTING.finer("Client Connected: " + ctx.channel());
	}
	
	@Override
	public void channelInactive(ChannelHandlerContext ctx)
	{
		LOGGER_ACCOUNTING.finer("Client Disconnected: " + ctx.channel());
		
		LoginServerThread.getInstance().sendLogout(getAccountName());
		
		if ((_player == null) || !_player.isInOfflineMode())
		{
			IdFactory.getInstance().releaseId(getObjectId());
			Disconnection.of(this).onDisconnection();
		}
	}
	
	@Override
	protected void channelRead0(ChannelHandlerContext ctx, IIncomingPacket<GameClient> packet)
	{
		try
		{
			packet.run(this);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Exception for: " + toString() + " on packet.run: " + packet.getClass().getSimpleName(), e);
		}
	}
	
	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause)
	{
	}
	
	public void closeNow()
	{
		if (_channel != null)
		{
			_channel.close();
		}
	}
	
	public void close(IClientOutgoingPacket packet)
	{
		sendPacket(packet);
		closeNow();
	}
	
	public void close(boolean toLoginScreen)
	{
		close(toLoginScreen ? ServerClose.STATIC_PACKET : LeaveWorld.STATIC_PACKET);
	}
	
	public Channel getChannel()
	{
		return _channel;
	}
	
	public byte[] enableCrypt()
	{
		final byte[] key = BlowFishKeygen.getRandomKey();
		_crypt.setKey(key);
		return key;
	}
	
	/**
	 * For loaded offline traders returns localhost address.
	 * @return cached connection IP address, for checking detached clients.
	 */
	public InetAddress getConnectionAddress()
	{
		return _addr;
	}
	
	public PlayerInstance getPlayer()
	{
		return _player;
	}
	
	public void setPlayer(PlayerInstance player)
	{
		_player = player;
	}
	
	public ReentrantLock getPlayerLock()
	{
		return _playerLock;
	}
	
	public FloodProtectors getFloodProtectors()
	{
		return _floodProtectors;
	}
	
	public void setGameGuardOk(boolean val)
	{
		_isAuthedGG = val;
	}
	
	public boolean isAuthedGG()
	{
		return _isAuthedGG;
	}
	
	public void setAccountName(String activeChar)
	{
		_accountName = activeChar;
		
		if (SecondaryAuthData.getInstance().isEnabled())
		{
			_secondaryAuth = new SecondaryPasswordAuth(this);
		}
	}
	
	public String getAccountName()
	{
		return _accountName;
	}
	
	public void setSessionId(SessionKey sk)
	{
		_sessionId = sk;
	}
	
	public SessionKey getSessionId()
	{
		return _sessionId;
	}
	
	public void sendPacket(IClientOutgoingPacket packet)
	{
		if (_isDetached || (packet == null))
		{
			return;
		}
		
		// TODO: Set as parameter to packets used?
		if (Config.MULTILANG_ENABLE && (_player != null))
		{
			final String lang = _player.getLang();
			if ((lang != null) && !lang.equals("en"))
			{
				if (packet instanceof SystemMessage)
				{
					((SystemMessage) packet).setLang(lang);
				}
				else if (packet instanceof NpcSay)
				{
					((NpcSay) packet).setLang(lang);
				}
				else if (packet instanceof ExShowScreenMessage)
				{
					((ExShowScreenMessage) packet).setLang(lang);
				}
				else if (packet instanceof NpcInfo)
				{
					((NpcInfo) packet).setLang(lang);
				}
			}
		}
		
				if (isSalvation140Client())
		{
			if ((packet instanceof UserInfo) && (_player != null))
			{
				_channel.writeAndFlush(new UserInfoSalvation140(_player));
				_channel.writeAndFlush(new ExUserInfoInvenWeightSalvation140(_player));
				packet = new ExUserInfoEquipSlotSalvation140(_player);
			}
			else if ((packet instanceof ExStorageMaxCount) && (_player != null))
			{
				packet = new ExStorageMaxCountSalvation140(_player);
			}
			else if ((packet instanceof ExQuestItemList) && (_player != null))
			{
				_channel.writeAndFlush(new ExQuestItemListSalvation140(1, _player));
				packet = new ExQuestItemListSalvation140(2, _player);
			}
			else if ((packet instanceof ItemList) && (_player != null))
			{
				_channel.writeAndFlush(new ItemListSalvation140(1, _player));
				_channel.writeAndFlush(new ItemListSalvation140(2, _player));
				_channel.writeAndFlush(new ExQuestItemListSalvation140(1, _player));
				_channel.writeAndFlush(new ExQuestItemListSalvation140(2, _player));
				_channel.writeAndFlush(new ExAdenaInvenCountSalvation140(_player));
				packet = new ExUserInfoInvenWeightSalvation140(_player);
			}
			else if ((packet instanceof BuyList) && (_player != null))
			{
				packet = new BuyListSalvation140((BuyList) packet, _player);
			}
			else if ((packet instanceof ExBuySellList) && (_player != null))
			{
				packet = new ExBuySellListSalvation140((ExBuySellList) packet, _player);
			}
			else if ((packet instanceof SkillList) && (_player != null))
			{
				packet = new SkillListSalvation140(_player);
			}
			else if (packet instanceof AbstractNpcInfo.NpcInfo)
			{
				packet = new NpcInfoSalvation140(((AbstractNpcInfo.NpcInfo) packet).getNpc());
			}
			else if ((packet instanceof ShortCutInit) && (_player != null))
			{
				packet = new ShortCutInitSalvation140(_player);
			}
			else if (packet instanceof ShortCutRegister)
			{
				packet = new ShortCutRegisterSalvation140((ShortCutRegister) packet);
			}
			else if (packet instanceof MyTargetSelected)
			{
				packet = new MyTargetSelectedSalvation140((MyTargetSelected) packet);
			}
			else if (packet instanceof Attack)
			{
				packet = new AttackSalvation140((Attack) packet);
			}
			else if (packet instanceof MagicSkillUse)
			{
				packet = new MagicSkillUseSalvation140((MagicSkillUse) packet);
			}
			else if (packet instanceof MagicSkillLaunched)
			{
				packet = new MagicSkillLaunchedSalvation140((MagicSkillLaunched) packet);
			}
			else if (packet instanceof StatusUpdate)
			{
				packet = new StatusUpdateSalvation140((StatusUpdate) packet);
			}
			else if (packet instanceof Die)
			{
				packet = new DieSalvation140((Die) packet);
			}
			else if (packet instanceof DropItem)
			{
				packet = new DropItemSalvation140((DropItem) packet);
			}
			else if (packet instanceof SpawnItem)
			{
				packet = new SpawnItemSalvation140((SpawnItem) packet);
			}
			else if (packet instanceof AbstractInventoryUpdate)
			{
				packet = new InventoryUpdateSalvation140((AbstractInventoryUpdate) packet);
			}
			else if (packet instanceof AbnormalStatusUpdate)
			{
				packet = new AbnormalStatusUpdateSalvation140((AbnormalStatusUpdate) packet);
			}
			else if (packet instanceof SocialAction)
			{
				packet = new SocialActionSalvation140((SocialAction) packet);
			}
			else if ((packet instanceof CharInfo) && (((CharInfo) packet).getPlayer() != null))
			{
				packet = new CharInfoSalvation140(((CharInfo) packet).getPlayer());
			}
			else if (packet instanceof TeleportToLocation)
			{
				final TeleportToLocation ttl = (TeleportToLocation) packet;
				_channel.writeAndFlush(new TeleportToLocationSalvation140(ttl));
				packet = new ExTeleportToLocationActivateSalvation140(ttl);
			}
			else if (packet instanceof NpcHtmlMessage)
			{
				packet = new NpcHtmlMessageSalvation140((NpcHtmlMessage) packet);
			}
			else if (packet instanceof SystemMessage)
			{
				packet = new SystemMessageSalvation140((SystemMessage) packet);
			}
			else if (packet instanceof NpcSay)
			{
				packet = new NpcSaySalvation140((NpcSay) packet);
			}
			else if (packet instanceof ExUISetting)
			{
				packet = ExUISettingSalvation140.STATIC_PACKET;
			}
			else if (packet instanceof ExBasicActionList)
			{
				packet = ExBasicActionListSalvation140.STATIC_PACKET;
			}
			else if ((packet instanceof EtcStatusUpdate) && (_player != null))
			{
				packet = new EtcStatusUpdateSalvation140(_player);
			}
			else if (packet instanceof ExRotation)
			{
				packet = new ExRotationSalvation140((ExRotation) packet);
			}
			else if ((packet instanceof HennaInfo) && (_player != null))
			{
				packet = new HennaInfoSalvation140(_player);
			}
			else if (packet instanceof SendMacroList)
			{
				packet = new SendMacroListSalvation140((SendMacroList) packet);
			}
			else if ((packet instanceof FriendList) && (_player != null))
			{
				packet = new FriendListSalvation140(_player);
			}
			else if (packet instanceof TutorialShowHtml)
			{
				packet = new TutorialShowHtmlSalvation140((TutorialShowHtml) packet);
			}
			else if ((packet instanceof TradeStart) && (_player != null))
			{
				_channel.writeAndFlush(new TradeStartSalvation140(1, _player));
				packet = new TradeStartSalvation140(2, _player);
			}
			else if (packet instanceof TradeOwnAdd)
			{
				final TradeOwnAdd toa = (TradeOwnAdd) packet;
				_channel.writeAndFlush(new TradeOwnAddSalvation140(1, toa));
				packet = new TradeOwnAddSalvation140(2, toa);
			}
			else if (packet instanceof TradeOtherAdd)
			{
				final TradeOtherAdd toa = (TradeOtherAdd) packet;
				_channel.writeAndFlush(new TradeOtherAddSalvation140(1, toa));
				packet = new TradeOtherAddSalvation140(2, toa);
			}
			else if (packet instanceof WareHouseDepositList)
			{
				final WareHouseDepositList wh = (WareHouseDepositList) packet;
				_channel.writeAndFlush(new WareHouseDepositListSalvation140(1, wh));
				packet = new WareHouseDepositListSalvation140(2, wh);
			}
			else if (packet instanceof WareHouseWithdrawalList)
			{
				final WareHouseWithdrawalList wh = (WareHouseWithdrawalList) packet;
				_channel.writeAndFlush(new WareHouseWithdrawalListSalvation140(1, wh, _player));
				packet = new WareHouseWithdrawalListSalvation140(2, wh, _player);
			}
			else if (packet instanceof MultiSellList)
			{
				packet = new MultiSellListSalvation140((MultiSellList) packet);
			}
			else if (packet instanceof PartySmallWindowAll)
			{
				packet = new PartySmallWindowAllSalvation140((PartySmallWindowAll) packet);
			}
			else if (packet instanceof PartySmallWindowAdd)
			{
				packet = new PartySmallWindowAddSalvation140((PartySmallWindowAdd) packet);
			}
			else if (packet instanceof PartySmallWindowUpdate)
			{
				packet = new PartySmallWindowUpdateSalvation140((PartySmallWindowUpdate) packet);
			}
			else if (packet instanceof PartySpelled)
			{
				packet = new PartySpelledSalvation140((PartySpelled) packet);
			}
			else if (packet instanceof PledgeShowMemberListAll)
			{
				packet = new PledgeShowMemberListAllSalvation140((PledgeShowMemberListAll) packet);
			}
			else if (packet instanceof PledgeShowMemberListUpdate)
			{
				packet = new PledgeShowMemberListUpdateSalvation140((PledgeShowMemberListUpdate) packet);
			}
			else if (packet instanceof PledgeStatusChanged)
			{
				packet = new PledgeStatusChangedSalvation140((PledgeStatusChanged) packet);
			}
			else if (packet instanceof PledgeSkillList)
			{
				packet = new PledgeSkillListSalvation140((PledgeSkillList) packet);
			}
			else if (packet instanceof PledgeCrest)
			{
				packet = new PledgeCrestSalvation140((PledgeCrest) packet);
			}
			else if (packet instanceof PledgeShowInfoUpdate)
			{
				packet = new PledgeShowInfoUpdateSalvation140((PledgeShowInfoUpdate) packet);
			}
			else if (packet instanceof PetInfo)
			{
				packet = new PetInfoSalvation140((PetInfo) packet);
			}
			else if (packet instanceof PetStatusUpdate)
			{
				packet = new PetStatusUpdateSalvation140((PetStatusUpdate) packet);
			}
			else if (packet instanceof PetItemList)
			{
				packet = new PetItemListSalvation140((PetItemList) packet);
			}
			else if (packet instanceof EnchantResult)
			{
				packet = new EnchantResultSalvation140((EnchantResult) packet);
			}
			else if (packet instanceof ExPutEnchantTargetItemResult)
			{
				packet = new ExPutEnchantTargetItemResultSalvation140((ExPutEnchantTargetItemResult) packet);
			}
			else if (packet instanceof ExPutEnchantSupportItemResult)
			{
				packet = new ExPutEnchantSupportItemResultSalvation140((ExPutEnchantSupportItemResult) packet);
			}
			else if (packet instanceof ExOlympiadMode)
			{
				packet = new ExOlympiadModeSalvation140((ExOlympiadMode) packet);
			}
			else if (packet instanceof ExOlympiadUserInfo)
			{
				packet = new ExOlympiadUserInfoSalvation140((ExOlympiadUserInfo) packet);
			}
			else if (packet instanceof ExOlympiadSpelledInfo)
			{
				packet = new ExOlympiadSpelledInfoSalvation140((ExOlympiadSpelledInfo) packet);
			}
			else if (packet instanceof ExAutoSoulShot)
			{
				packet = new ExAutoSoulShotSalvation140((ExAutoSoulShot) packet);
			}
			else if (packet instanceof AcquireSkillList)
			{
				packet = new AcquireSkillListSalvation140((AcquireSkillList) packet);
			}
			else if (packet instanceof PledgeInfo)
			{
				packet = new PledgeInfoSalvation140((PledgeInfo) packet);
			}
			else if (packet instanceof PrivateStoreManageListSell)
			{
				final PrivateStoreManageListSell ps = (PrivateStoreManageListSell) packet;
				_channel.writeAndFlush(new PrivateStoreManageListSellSalvation140(1, ps));
				packet = new PrivateStoreManageListSellSalvation140(2, ps);
			}
			else if (packet instanceof PrivateStoreListSell)
			{
				packet = new PrivateStoreListSellSalvation140((PrivateStoreListSell) packet);
			}
			else if (packet instanceof PrivateStoreManageListBuy)
			{
				final PrivateStoreManageListBuy ps = (PrivateStoreManageListBuy) packet;
				_channel.writeAndFlush(new PrivateStoreManageListBuySalvation140(1, ps));
				packet = new PrivateStoreManageListBuySalvation140(2, ps);
			}
			else if (packet instanceof PrivateStoreListBuy)
			{
				packet = new PrivateStoreListBuySalvation140((PrivateStoreListBuy) packet);
			}
			else if (packet instanceof ExNoticePostArrived)
			{
				packet = new ExNoticePostArrivedSalvation140((ExNoticePostArrived) packet);
			}
			// Lote 6: SHIFT_ONLY 0xFE:xxxx packets via generic rewriter
			else if (packet instanceof ExShowVariationMakeWindow) { packet = new Salvation140ExOpcodeRewriter(packet, 0x52); }
			else if (packet instanceof ExShowVariationCancelWindow) { packet = new Salvation140ExOpcodeRewriter(packet, 0x53); }
			else if (packet instanceof ExPutItemResultForVariationMake) { packet = new Salvation140ExOpcodeRewriter(packet, 0x54); }
			else if (packet instanceof ExPutIntensiveResultForVariationMake) { packet = new Salvation140ExOpcodeRewriter(packet, 0x55); }
			else if (packet instanceof ExVariationResult) { packet = new Salvation140ExOpcodeRewriter(packet, 0x57); }
			else if (packet instanceof ExPutItemResultForVariationCancel) { packet = new Salvation140ExOpcodeRewriter(packet, 0x58); }
			else if (packet instanceof ExVariationCancelResult) { packet = new Salvation140ExOpcodeRewriter(packet, 0x59); }
			else if (packet instanceof ExShowBaseAttributeCancelWindow) { packet = new Salvation140ExOpcodeRewriter(packet, 0x75); }
			else if (packet instanceof ExBaseAttributeCancelResult) { packet = new Salvation140ExOpcodeRewriter(packet, 0x76); }
			else if (packet instanceof ExEnchantSkillResult) { packet = new Salvation140ExOpcodeRewriter(packet, 0xA8); }
			else if (packet instanceof ExChangePostState) { packet = new Salvation140ExOpcodeRewriter(packet, 0xB4); }
			else if (packet instanceof ExNoticePostSent) { packet = new Salvation140ExOpcodeRewriter(packet, 0xB5); }
			else if (packet instanceof ExDuelAskStart) { packet = new Salvation140ExOpcodeRewriter(packet, 0x4D); }
			else if (packet instanceof ExDuelReady) { packet = new Salvation140ExOpcodeRewriter(packet, 0x4E); }
			else if (packet instanceof ExDuelStart) { packet = new Salvation140ExOpcodeRewriter(packet, 0x4F); }
			else if (packet instanceof ExDuelEnd) { packet = new Salvation140ExOpcodeRewriter(packet, 0x50); }
			else if (packet instanceof ExDuelUpdateUserInfo) { packet = new Salvation140ExOpcodeRewriter(packet, 0x51); }
			else if (packet instanceof PledgeReceivePowerInfo) { packet = new Salvation140ExOpcodeRewriter(packet, 0x3E); }
			else if (packet instanceof PledgeReceiveSubPledgeCreated) { packet = new Salvation140ExOpcodeRewriter(packet, 0x41); }
			else if (packet instanceof ExQuestNpcLogList) { packet = new Salvation140ExOpcodeRewriter(packet, 0xC6); }
			else if (packet instanceof ExGetBookMarkInfoPacket) { packet = new Salvation140ExOpcodeRewriter(packet, 0x85); }
			else if (packet instanceof ExOlympiadMatchList) { packet = new Salvation140ExOpcodeRewriter(packet, 0xD5); }
			// Lote 6: Changed-payload adapters
			else if (packet instanceof ExPutCommissionResultForVariationMake) { packet = new ExPutCommissionResultForVariationMakeSalvation140((ExPutCommissionResultForVariationMake) packet); }
			else if (packet instanceof ExChooseInventoryAttributeItem) { packet = new ExChooseInventoryAttributeItemSalvation140((ExChooseInventoryAttributeItem) packet, _player); }
			else if (packet instanceof ExAttributeEnchantResult) { packet = new ExAttributeEnchantResultSalvation140((ExAttributeEnchantResult) packet); }
			else if (packet instanceof AcquireSkillInfo) { packet = new AcquireSkillInfoSalvation140((AcquireSkillInfo) packet); }
			else if (packet instanceof ExEnchantSkillList) { packet = new ExEnchantSkillListSalvation140((ExEnchantSkillList) packet); }
			else if (packet instanceof ExEnchantSkillInfo) { packet = new ExEnchantSkillInfoSalvation140((ExEnchantSkillInfo) packet); }
			else if (packet instanceof ExEnchantSkillInfoDetail) { packet = new ExEnchantSkillInfoDetailSalvation140((ExEnchantSkillInfoDetail) packet); }
			else if (packet instanceof ExShowReceivedPostList) { packet = new ExShowReceivedPostListSalvation140((ExShowReceivedPostList) packet); }
			else if (packet instanceof ExShowSentPostList) { packet = new ExShowSentPostListSalvation140((ExShowSentPostList) packet); }
			else if (packet instanceof ExReplyReceivedPost) { packet = new ExReplyReceivedPostSalvation140((ExReplyReceivedPost) packet); }
			else if (packet instanceof ExReplySentPost) { packet = new ExReplySentPostSalvation140((ExReplySentPost) packet); }
			else if (packet instanceof ExReplyPostItemList)
			{
				final ExReplyPostItemList pl = (ExReplyPostItemList) packet;
				_channel.writeAndFlush(new ExReplyPostItemListSalvation140(1, pl));
				packet = new ExReplyPostItemListSalvation140(2, pl);
			}
			else if (packet instanceof ExHeroList) { packet = new ExHeroListSalvation140((ExHeroList) packet); }
			else if (packet instanceof ExFishingStart) { packet = new ExFishingStartSalvation140((ExFishingStart) packet); }
			else if (packet instanceof AllyCrest) { packet = new AllyCrestSalvation140((AllyCrest) packet); }
			else if (packet instanceof PledgeReceiveWarList) { packet = new PledgeReceiveWarListSalvation140((PledgeReceiveWarList) packet); }
			// Lote 7: Airships, Territory Wars, Castle/Fortress, Cratae's Cube
			else if (packet instanceof ExAirShipInfo) { packet = new Salvation140ExOpcodeRewriter(packet, 0x61); }
			else if (packet instanceof ExGetOnAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x64); }
			else if (packet instanceof ExGetOffAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x65); }
			else if (packet instanceof ExMoveToLocationAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x66); }
			else if (packet instanceof ExStopMoveAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x67); }
			else if (packet instanceof ExMoveToLocationInAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x6E); }
			else if (packet instanceof ExStopMoveInAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x6F); }
			else if (packet instanceof ExValidateLocationInAirShip) { packet = new Salvation140ExOpcodeRewriter(packet, 0x70); }
			else if (packet instanceof ExAirShipTeleportList) { packet = new Salvation140ExOpcodeRewriter(packet, 0x9B); }
			else if (packet instanceof ExShowTerritory) { packet = new Salvation140ExOpcodeRewriter(packet, 0x8D); }
			else if (packet instanceof ExShowDominionRegistry) { packet = new Salvation140ExOpcodeRewriter(packet, 0x91); }
			else if (packet instanceof ExDominionWarStart) { packet = new Salvation140ExOpcodeRewriter(packet, 0xA4); }
			else if (packet instanceof ExDominionWarEnd) { packet = new Salvation140ExOpcodeRewriter(packet, 0xA5); }
			else if (packet instanceof ExShowFortressMapInfo) { packet = new Salvation140ExOpcodeRewriter(packet, 0x7E); }
			else if (packet instanceof ExShowCastleInfo) { packet = ExShowCastleInfoSalvation140.STATIC_PACKET; }
			else if (packet instanceof ExCubeGameEnd) { packet = new ExCubeGameEndSalvation140((ExCubeGameEnd) packet); }
			else if (packet instanceof ExCubeGameAddPlayer || packet instanceof ExCubeGameRemovePlayer || packet instanceof ExCubeGameChangeTeam || packet instanceof ExCubeGameChangeTimeToStart || packet instanceof ExCubeGameCloseUI || packet instanceof ExCubeGameRequestReady || packet instanceof ExCubeGameTeamList) { packet = new Salvation140ExOpcodeRewriter(packet, 0x98); }
			else if (packet instanceof ExCubeGameChangePoints || packet instanceof ExCubeGameExtendedChangePoints) { packet = new Salvation140ExOpcodeRewriter(packet, 0x99); }
			else if (!((packet instanceof KeyPacket)
				|| (packet instanceof LoginResult)
				|| (packet instanceof LoginFail)
				|| (packet instanceof CharSelectionInfo)
				|| (packet instanceof CharCreateOk)
				|| (packet instanceof CharCreateFail)
				|| (packet instanceof NewCharacterSuccess)
				|| (packet instanceof ExIsCharNameCreatable)
				|| (packet instanceof Ex2ndPasswordCheckSalvation140)
				|| (packet instanceof CharSelected)
				|| (packet instanceof UserInfoSalvation140)
				|| (packet instanceof ExUserInfoInvenWeightSalvation140)
				|| (packet instanceof ExUserInfoEquipSlotSalvation140)
				|| (packet instanceof ExStorageMaxCountSalvation140)
				|| (packet instanceof ExQuestItemListSalvation140)
				|| (packet instanceof ExAdenaInvenCountSalvation140)
				|| (packet instanceof BuyListSalvation140)
				|| (packet instanceof ExBuySellListSalvation140)
				|| (packet instanceof ShowBoard)
				|| (packet instanceof NpcSay)
				|| (packet instanceof ExShowScreenMessage)
				|| (packet instanceof ItemListSalvation140)
				|| (packet instanceof SkillListSalvation140)
				|| (packet instanceof NpcInfoSalvation140)
				|| (packet instanceof ShortCutInitSalvation140)
				|| (packet instanceof ShortCutRegisterSalvation140)
				|| (packet instanceof ConfirmDlg)
				|| (packet instanceof MyTargetSelectedSalvation140)
				|| (packet instanceof NpcHtmlMessageSalvation140)
				|| (packet instanceof SystemMessageSalvation140)
				|| (packet instanceof NpcSaySalvation140)
				|| (packet instanceof ExUISettingSalvation140)
				|| (packet instanceof ExBasicActionListSalvation140)
				|| (packet instanceof ExOneDayReceiveRewardListSalvation140)
				|| (packet instanceof ExConnectedTimeAndGettableRewardSalvation140)
				|| (packet instanceof ExVipAttendanceItemListSalvation140)
				|| (packet instanceof ExConfirmVipAttendanceCheckSalvation140)
				|| (packet instanceof EtcStatusUpdateSalvation140)
				|| (packet instanceof ExRotationSalvation140)
				|| (packet instanceof HennaInfoSalvation140)
				|| (packet instanceof SendMacroListSalvation140)
				|| (packet instanceof FriendListSalvation140)
				|| (packet instanceof TutorialShowHtmlSalvation140)
				|| (packet instanceof TradeStartSalvation140)
				|| (packet instanceof TradeOwnAddSalvation140)
				|| (packet instanceof TradeOtherAddSalvation140)
				|| (packet instanceof WareHouseDepositListSalvation140)
				|| (packet instanceof WareHouseWithdrawalListSalvation140)
				|| (packet instanceof MultiSellListSalvation140)
				|| (packet instanceof ChangeWaitType)
				|| (packet instanceof ChangeMoveType)
				|| (packet instanceof ChairSit)
				|| (packet instanceof SendTradeRequest)
				|| (packet instanceof TradeDone)
				|| (packet instanceof AskJoinParty)
				|| (packet instanceof JoinParty)
				|| (packet instanceof QuestList)
				|| (packet instanceof SkillCoolTime)
				|| (packet instanceof ExSetCompassZoneCode)
				|| (packet instanceof StaticObject)
				|| (packet instanceof TutorialCloseHtml)
				|| (packet instanceof PartySmallWindowAllSalvation140)
				|| (packet instanceof PartySmallWindowAddSalvation140)
				|| (packet instanceof PartySmallWindowUpdateSalvation140)
				|| (packet instanceof PartySpelledSalvation140)
				|| (packet instanceof PartySmallWindowDelete)
				|| (packet instanceof PartySmallWindowDeleteAll)
				|| (packet instanceof PartyMemberPosition)
				|| (packet instanceof PledgeShowMemberListAllSalvation140)
				|| (packet instanceof PledgeShowMemberListUpdateSalvation140)
				|| (packet instanceof PledgeStatusChangedSalvation140)
				|| (packet instanceof PledgeSkillListSalvation140)
				|| (packet instanceof PledgeCrestSalvation140)
				|| (packet instanceof PledgeShowInfoUpdateSalvation140)
				|| (packet instanceof PledgeShowMemberListAdd)
				|| (packet instanceof PledgeShowMemberListDelete)
				|| (packet instanceof PledgeShowMemberListDeleteAll)
				|| (packet instanceof PetInfoSalvation140)
				|| (packet instanceof PetStatusUpdateSalvation140)
				|| (packet instanceof PetItemListSalvation140)
				|| (packet instanceof PetDelete)
				|| (packet instanceof ChooseInventoryItem)
				|| (packet instanceof EnchantResultSalvation140)
				|| (packet instanceof ExPutEnchantTargetItemResultSalvation140)
				|| (packet instanceof ExPutEnchantSupportItemResultSalvation140)
				|| (packet instanceof ExPutEnchantScrollItemResultSalvation140)
				|| (packet instanceof ExRemoveEnchantSupportItemResultSalvation140)
				|| (packet instanceof ExOlympiadMatchEnd)
				|| (packet instanceof ExOlympiadModeSalvation140)
				|| (packet instanceof ExOlympiadUserInfoSalvation140)
				|| (packet instanceof ExOlympiadSpelledInfoSalvation140)
				|| (packet instanceof SiegeInfo)
				|| (packet instanceof SiegeAttackerList)
				|| (packet instanceof SiegeDefenderList)
				|| (packet instanceof PrivateStoreMsgSell)
				|| (packet instanceof PrivateStoreMsgBuy)
				|| (packet instanceof ExAutoSoulShotSalvation140)
				|| (packet instanceof AcquireSkillListSalvation140)
				|| (packet instanceof AcquireSkillDone)
				|| (packet instanceof PledgeInfoSalvation140)
				|| (packet instanceof PrivateStoreManageListSellSalvation140)
				|| (packet instanceof PrivateStoreListSellSalvation140)
				|| (packet instanceof PrivateStoreManageListBuySalvation140)
				|| (packet instanceof PrivateStoreListBuySalvation140)
				|| (packet instanceof ExNoticePostArrivedSalvation140)
				|| (packet instanceof RecipeBookItemList)
				|| (packet instanceof RecipeItemMakeInfo)
				|| (packet instanceof RecipeShopManageList)
				|| (packet instanceof RecipeShopMsg)
				|| (packet instanceof RecipeShopSellList)
				|| (packet instanceof Salvation140ExOpcodeRewriter)
				|| (packet instanceof ExPutCommissionResultForVariationMakeSalvation140)
				|| (packet instanceof ExChooseInventoryAttributeItemSalvation140)
				|| (packet instanceof ExAttributeEnchantResultSalvation140)
				|| (packet instanceof AcquireSkillInfoSalvation140)
				|| (packet instanceof ExEnchantSkillListSalvation140)
				|| (packet instanceof ExEnchantSkillInfoSalvation140)
				|| (packet instanceof ExEnchantSkillInfoDetailSalvation140)
				|| (packet instanceof ExShowReceivedPostListSalvation140)
				|| (packet instanceof ExShowSentPostListSalvation140)
				|| (packet instanceof ExReplyReceivedPostSalvation140)
				|| (packet instanceof ExReplySentPostSalvation140)
				|| (packet instanceof ExReplyPostItemListSalvation140)
				|| (packet instanceof ExHeroListSalvation140)
				|| (packet instanceof ExFishingStartSalvation140)
				|| (packet instanceof AllyCrestSalvation140)
				|| (packet instanceof PledgeReceiveWarListSalvation140)
				|| (packet instanceof PartyMatchDetail)
				|| (packet instanceof ExPartyRoomMember)
				|| (packet instanceof ExListPartyMatchingWaitingRoom)
				|| (packet instanceof ExShowManorDefaultInfo)
				|| (packet instanceof ExFishingEnd)
				|| (packet instanceof ExFishingStartCombat)
				|| (packet instanceof ExFishingHpRegen)
				|| (packet instanceof ExShowCastleInfoSalvation140)
				|| (packet instanceof ExCubeGameEndSalvation140)
				|| (packet instanceof ExShowFortressInfo)
				|| (packet instanceof ExShowFortressSiegeInfo)
				|| (packet instanceof ExShowAgitInfo)
				|| (packet instanceof VehicleInfo)
				|| (packet instanceof VehicleDeparture)
				|| (packet instanceof VehicleCheckLocation)
				|| (packet instanceof VehicleStarted)
				|| (packet instanceof GetOnVehicle)
				|| (packet instanceof GetOffVehicle)
				|| (packet instanceof MoveToLocationInVehicle)
				|| (packet instanceof StopMoveInVehicle)
				|| (packet instanceof ValidateLocationInVehicle)
				|| (packet instanceof TargetSelected)
				|| (packet instanceof TargetUnselected)
				|| (packet instanceof SystemMessage)
				|| (packet instanceof ShowMiniMap)
				|| (packet instanceof DeleteObject)
				|| (packet instanceof CreatureSay)
				|| (packet instanceof PlaySound)
				|| (packet instanceof MoveToLocation)
				|| (packet instanceof ValidateLocation)
				|| (packet instanceof StopMove)
				|| (packet instanceof ActionFailed)
				|| (packet instanceof SunRise)
				|| (packet instanceof SunSet)
				|| (packet instanceof ClientSetTime)
				|| (packet instanceof ServerClose)
				|| (packet instanceof LeaveWorld)
				|| (packet instanceof RestartResponse)
				|| (packet instanceof TeleportToLocationSalvation140)
				|| (packet instanceof ExTeleportToLocationActivateSalvation140)
				|| (packet instanceof AttackSalvation140)
				|| (packet instanceof MagicSkillUseSalvation140)
				|| (packet instanceof MagicSkillLaunchedSalvation140)
				|| (packet instanceof StatusUpdateSalvation140)
				|| (packet instanceof DieSalvation140)
				|| (packet instanceof DropItemSalvation140)
				|| (packet instanceof SpawnItemSalvation140)
				|| (packet instanceof InventoryUpdateSalvation140)
				|| (packet instanceof AbnormalStatusUpdateSalvation140)
				|| (packet instanceof SocialActionSalvation140)
				|| (packet instanceof CharInfoSalvation140)
				|| (packet instanceof Revive)
				|| (packet instanceof MoveToPawn)
				|| (packet instanceof GetItem)))
			{
				final String pktName = packet.getClass().getSimpleName();
				if (SALVATION140_SKIPPED_LOGGED.add(pktName))
				{
					LOGGER.info("[Salvation140] Skipped unported H5 server packet: " + pktName);
				}
				packet.runImpl(_player);
				return;
			}
		}
		
		// Write into the channel.
		_channel.writeAndFlush(packet);
		
		// Run packet implementation.
		packet.runImpl(_player);
	}
	
	/**
	 * @param smId
	 */
	public void sendPacket(SystemMessageId smId)
	{
		sendPacket(new SystemMessage(smId));
	}
	
	public boolean isDetached()
	{
		return _isDetached;
	}
	
	public void setDetached(boolean b)
	{
		_isDetached = b;
	}
	
	/**
	 * Method to handle character deletion
	 * @param characterSlot
	 * @return a byte:
	 *         <li>-1: Error: No char was found for such charslot, caught exception, etc...
	 *         <li>0: character is not member of any clan, proceed with deletion
	 *         <li>1: character is member of a clan, but not clan leader
	 *         <li>2: character is clan leader
	 */
	public byte markToDeleteChar(int characterSlot)
	{
		final int objectId = getObjectIdForSlot(characterSlot);
		
		if (objectId < 0)
		{
			return -1;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("SELECT clanId FROM characters WHERE charId=?"))
		{
			statement.setInt(1, objectId);
			byte answer = 0;
			try (ResultSet rs = statement.executeQuery())
			{
				final int clanId = rs.next() ? rs.getInt(1) : 0;
				if (clanId != 0)
				{
					final Clan clan = ClanTable.getInstance().getClan(clanId);
					
					if (clan == null)
					{
						answer = 0; // jeezes!
					}
					else if (clan.getLeaderId() == objectId)
					{
						answer = 2;
					}
					else
					{
						answer = 1;
					}
				}
				
				// Setting delete time
				if (answer == 0)
				{
					if (Config.DELETE_DAYS == 0)
					{
						deleteCharByObjId(objectId);
					}
					else
					{
						try (PreparedStatement ps2 = con.prepareStatement("UPDATE characters SET deletetime=? WHERE charId=?"))
						{
							ps2.setLong(1, System.currentTimeMillis() + (Config.DELETE_DAYS * 86400000)); // 24*60*60*1000 = 86400000
							ps2.setInt(2, objectId);
							ps2.execute();
						}
					}
					
					LOGGER_ACCOUNTING.info("Delete, " + objectId + ", " + this);
				}
			}
			return answer;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error updating delete time of character.", e);
			return -1;
		}
	}
	
	public void restore(int characterSlot)
	{
		final int objectId = getObjectIdForSlot(characterSlot);
		if (objectId < 0)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("UPDATE characters SET deletetime=0 WHERE charId=?"))
		{
			statement.setInt(1, objectId);
			statement.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring character.", e);
		}
		
		LOGGER_ACCOUNTING.info("Restore, " + objectId + ", " + this);
	}
	
	public static void deleteCharByObjId(int objid)
	{
		if (objid < 0)
		{
			return;
		}
		
		CharNameTable.getInstance().removeName(objid);
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_contacts WHERE charId=? OR contactId=?"))
			{
				ps.setInt(1, objid);
				ps.setInt(2, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_friends WHERE charId=? OR friendId=?"))
			{
				ps.setInt(1, objid);
				ps.setInt(2, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_hennas WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_macroses WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_quests WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_recipebook WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_shortcuts WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_skills WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_skills_save WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_subclasses WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM heroes WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM olympiad_nobles WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM seven_signs WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM pets WHERE item_obj_id IN (SELECT object_id FROM items WHERE items.owner_id=?)"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM item_attributes WHERE itemId IN (SELECT object_id FROM items WHERE items.owner_id=?)"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM items WHERE owner_id=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM merchant_lease WHERE player_id=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_raid_points WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_reco_bonus WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_instance_time WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM character_variables WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM characters WHERE charId=?"))
			{
				ps.setInt(1, objid);
				ps.execute();
			}
			
			if (Config.ALLOW_WEDDING)
			{
				try (PreparedStatement ps = con.prepareStatement("DELETE FROM mods_wedding WHERE player1Id = ? OR player2Id = ?"))
				{
					ps.setInt(1, objid);
					ps.setInt(2, objid);
					ps.execute();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error deleting character.", e);
		}
	}
	
	public PlayerInstance load(int characterSlot)
	{
		final int objectId = getObjectIdForSlot(characterSlot);
		if (objectId < 0)
		{
			return null;
		}
		
		PlayerInstance player = World.getInstance().getPlayer(objectId);
		if (player != null)
		{
			// exploit prevention, should not happens in normal way
			if (player.isOnlineInt() == 1)
			{
				LOGGER.severe("Attempt of double login: " + player.getName() + "(" + objectId + ") " + _accountName);
			}
			Disconnection.of(player).defaultSequence(false);
			return null;
		}
		
		player = PlayerInstance.load(objectId);
		if (player != null)
		{
			// prevent some values for each login
			player.setRunning(); // running is default
			player.standUp(); // standing is default
			
			player.refreshOverloaded();
			player.refreshExpertisePenalty();
		}
		else
		{
			LOGGER.severe("Could not restore in slot: " + characterSlot);
		}
		
		return player;
	}
	
	/**
	 * @param chars
	 */
	public void setCharSelection(CharSelectInfoPackage[] chars)
	{
		_charSlotMapping = chars;
	}
	
	public CharSelectInfoPackage getCharSelection(int charslot)
	{
		if ((_charSlotMapping == null) || (charslot < 0) || (charslot >= _charSlotMapping.length))
		{
			return null;
		}
		return _charSlotMapping[charslot];
	}
	
	public SecondaryPasswordAuth getSecondaryAuth()
	{
		return _secondaryAuth;
	}
	
	/**
	 * @param characterSlot
	 * @return
	 */
	private int getObjectIdForSlot(int characterSlot)
	{
		final CharSelectInfoPackage info = getCharSelection(characterSlot);
		if (info == null)
		{
			LOGGER.warning(toString() + " tried to delete Character in slot " + characterSlot + " but no characters exits at that slot.");
			return -1;
		}
		return info.getObjectId();
	}
	
	/**
	 * Produces the best possible string representation of this client.
	 */
	@Override
	public String toString()
	{
		try
		{
			final InetAddress address = _addr;
			final ConnectionState state = (ConnectionState) getConnectionState();
			switch (state)
			{
				case CONNECTED:
				{
					return "[IP: " + (address == null ? "disconnected" : address.getHostAddress()) + "]";
				}
				case AUTHENTICATED:
				{
					return "[Account: " + _accountName + " - IP: " + (address == null ? "disconnected" : address.getHostAddress()) + "]";
				}
				case ENTERING:
				case IN_GAME:
				{
					return "[Character: " + (_player == null ? "disconnected" : _player.getName() + "[" + _player.getObjectId() + "]") + " - Account: " + _accountName + " - IP: " + (address == null ? "disconnected" : address.getHostAddress()) + "]";
				}
				default:
				{
					throw new IllegalStateException("Missing state on switch");
				}
			}
		}
		catch (NullPointerException e)
		{
			return "[Character read failed due to disconnect]";
		}
	}
	
	public boolean isProtocolOk()
	{
		return _protocol;
	}

	public int getProtocolVersion()
	{
		return _protocolVersion;
	}

	public ClientProtocolProfile getProtocolProfile()
	{
		return _protocolProfile;
	}

	public void setProtocolVersion(int protocolVersion)
	{
		_protocolVersion = protocolVersion;
		_protocolProfile = ClientProtocolProfile.forProtocolVersion(protocolVersion);
	}

	public boolean isHighFiveClient()
	{
		return _protocolProfile == ClientProtocolProfile.HIGH_FIVE;
	}

	public boolean isSalvation140Client()
	{
		return _protocolProfile == ClientProtocolProfile.SALVATION_140;
	}

	public void setProtocolOk(boolean b)
	{
		_protocol = b;
	}
	
	public void setClientTracert(int[][] tracert)
	{
		trace = tracert;
	}
	
	public int[][] getTrace()
	{
		return trace;
	}
	
	public void sendActionFailed()
	{
		sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	public ICrypt getCrypt()
	{
		return _crypt;
	}
}

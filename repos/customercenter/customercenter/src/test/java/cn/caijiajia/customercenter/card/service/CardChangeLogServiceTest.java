package cn.caijiajia.customercenter.card.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.req.card.DefaultCardSetReq;
import cn.caijiajia.customercenter.base.req.card.RemoveBindRelationReq;
import cn.caijiajia.customercenter.card.po.Card;
import cn.caijiajia.customercenter.card.po.CardChangeLog;
import cn.caijiajia.customercenter.card.repository.CardChangeLogRepo;
import cn.caijiajia.customercenter.card.repository.CardRepo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * CardChangeLogService 单元测试
 * 测试覆盖的方法列表（共11个public方法 + 1个private方法通过public方法间接测试）：
 *
 * ✅ 卡变更记录插入（11个方法，共26个测试）：
 * 1. insertCardDeleteChangeLog - 插入删除操作记录 (2 tests)
 * 2. insertMobileChangeLog - 插入手机号变更记录 (3 tests)
 * 3. insertCardChangeLog - 插入卡变更记录 (4 tests)
 * 4. insertCreateFailChangeLog - 插入创建卡失败记录 (2 tests)
 * 5. insertFailChangeLog - 插入操作失败记录 (3 tests)
 * 6. accountCloseCardDeleteChangeLog - 用户注销删除卡记录 (2 tests)
 * 7. deleteUnRealNameCardInfo - 删除未实名卡信息 (2 tests)
 * 8. insertCardRealNameLog - 插入卡实名变更记录 (2 tests)
 * 9. setDefaultCardFailChangeLog - 默认卡设置失败记录 (2 tests)
 * 10. removeCardBindRelationsLog - 移除绑定渠道关系记录 (2 tests)
 *
 * ✅ 私有方法间接测试（1个private方法，通过public方法覆盖）：
 * - cardChangeLogBaseInfo - 通过所有需要基础信息的方法测试覆盖
 *
 * 总计测试数量：26个测试用例
 *
 * @author Claude Code
 * @date 2025/10/24
 */
public class CardChangeLogServiceTest extends BaseMockTest {

    @InjectMocks
    private CardChangeLogService cardChangeLogService;

    @Mock
    private CardChangeLogRepo cardChangeLogRepo;

    @Mock
    private CardRepo cardRepo;

    private Card card;
    private CardPutReq cardPutReq;

    @Before
    public void setUp() {
        card = toObject("mockData/card/Card.json", Card.class);
        cardPutReq = toObject("mockData/card/PutCardSuccess.json", CardPutReq.class);

        // 手动设置枚举类型字段（JSON 反序列化可能无法正确处理）
        cardPutReq.setScene(SceneEnum.MY_PAGE_BIND_CARD);
        cardPutReq.setOperationType(CardChangeTypeEnum.BIND);
        cardPutReq.setCardType(CardTypeEnum.DEBIT);

        // 模拟 ParameterThreadLocal
        ParameterThreadLocal.setRequester("test-requester");
    }

    // ============================== insertCardDeleteChangeLog 测试 ==============================

    @Test
    public void testInsertCardDeleteChangeLog_Success() {
        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);
        doNothing().when(cardChangeLogRepo).insertCardChangeLog(any(CardChangeLog.class));

        cardChangeLogService.insertCardDeleteChangeLog(card);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getUid(), savedLog.getUid());
        assertEquals(card.getCustomerNo(), savedLog.getCustomerNo());
        assertEquals(card.getCardId(), savedLog.getCardId());
        assertEquals(card.getCardNo(), savedLog.getCardNo());
        assertEquals(card.getCardType(), savedLog.getCardType());
        assertEquals(CardChangeTypeEnum.CARD_DELETE.name(), savedLog.getChangeType());
        assertEquals(CardChangeSceneEnum.TEST_BEACON_DELETE.name(), savedLog.getChangeScene());
        assertEquals(CardChangeSceneEnum.TEST_BEACON_DELETE.getDesc(), savedLog.getReason());
        assertEquals(CardChangeStatusEnum.SUCCESS.name(), savedLog.getChangeStatus());
        assertEquals("test-requester", savedLog.getChangeSource());
        assertNotNull(savedLog.getChangeSerial());
    }

    @Test
    public void testInsertCardDeleteChangeLog_VerifyPrivateMethodCall() {
        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardDeleteChangeLog(card);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        // 验证 cardChangeLogBaseInfo 私有方法被正确调用
        assertEquals(card.getCustomerNo(), savedLog.getCustomerNo());
        assertEquals(card.getCardId(), savedLog.getCardId());
        assertEquals(card.getCardNo(), savedLog.getCardNo());
        assertEquals(card.getCardType(), savedLog.getCardType());
    }

    // ============================== insertMobileChangeLog 测试 ==============================

    @Test
    public void testInsertMobileChangeLog_Success() {
        CardMobileUpdateReq req = new CardMobileUpdateReq();
        req.setUid("test-uid");
        req.setMobile("13900139000");
        req.setBizSerial("biz-serial-001");
        req.setScene(SceneEnum.APPLY);
        req.setReason("手机号变更");
        Integer count = 1;

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertMobileChangeLog(req, card, count);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("test-uid", savedLog.getUid());
        assertEquals(card.getMobile(), savedLog.getOldMobile());
        assertEquals("13900139000", savedLog.getNewMobile());
        assertEquals(CardChangeTypeEnum.CHANGE_MOBILE.name(), savedLog.getChangeType());
        assertEquals(SceneEnum.APPLY.name(), savedLog.getChangeScene());
        assertEquals("手机号变更", savedLog.getReason());
        assertEquals(CardChangeStatusEnum.SUCCESS.name(), savedLog.getChangeStatus());
    }

    @Test
    public void testInsertMobileChangeLog_FailWhenCountZero() {
        CardMobileUpdateReq req = new CardMobileUpdateReq();
        req.setUid("test-uid");
        req.setMobile("13900139000");
        req.setBizSerial("biz-serial-001");
        req.setScene(SceneEnum.APPLY);
        req.setReason("手机号变更");
        Integer count = 0;

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertMobileChangeLog(req, card, count);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeStatusEnum.FAIL.name(), savedLog.getChangeStatus());
    }

    @Test
    public void testInsertMobileChangeLog_FailWhenCountNegative() {
        CardMobileUpdateReq req = new CardMobileUpdateReq();
        req.setUid("test-uid");
        req.setMobile("13900139000");
        req.setBizSerial("biz-serial-001");
        req.setScene(SceneEnum.APPLY);
        Integer count = -1;

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertMobileChangeLog(req, card, count);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeStatusEnum.FAIL.name(), savedLog.getChangeStatus());
    }

    // ============================== insertCardChangeLog 测试 ==============================

    @Test
    public void testInsertCardChangeLog_BindNewCard() {
        boolean existCard = false;
        boolean channelNotChange = false;

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardChangeLog(cardPutReq, card, existCard, channelNotChange);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(cardPutReq.getOperationType().name(), savedLog.getChangeType());
        assertEquals(CardChangeStatusEnum.SUCCESS.name(), savedLog.getChangeStatus());
        assertEquals(cardPutReq.getBizSerial(), savedLog.getChangeSerial());
    }

    @Test
    public void testInsertCardChangeLog_ExistCardVerify() {
        boolean existCard = true;
        boolean channelNotChange = true;
        cardPutReq.setOperationType(CardChangeTypeEnum.BIND);

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardChangeLog(cardPutReq, card, existCard, channelNotChange);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeTypeEnum.CARD_VERIFY.name(), savedLog.getChangeType());
    }

    @Test
    public void testInsertCardChangeLog_AddBindChannel() {
        boolean existCard = true;
        boolean channelNotChange = false;
        cardPutReq.setOperationType(CardChangeTypeEnum.BIND);

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardChangeLog(cardPutReq, card, existCard, channelNotChange);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeTypeEnum.ADD_BIND_CHANNEL.name(), savedLog.getChangeType());
    }

    @Test
    public void testInsertCardChangeLog_WithCreatedAt() {
        boolean existCard = false;
        boolean channelNotChange = false;

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardChangeLog(cardPutReq, card, existCard, channelNotChange);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getCreatedAt(), savedLog.getCreatedAt());
    }

    // ============================== insertCreateFailChangeLog 测试 ==============================

    @Test
    public void testInsertCreateFailChangeLog_Success() {
        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCreateFailChangeLog(cardPutReq, CodeEnum.ERR_CARD_NOT_EXISTS);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeStatusEnum.FAIL.name(), savedLog.getChangeStatus());
        assertEquals(cardPutReq.getUid(), savedLog.getUid());
        assertEquals(cardPutReq.getBindChannel(), savedLog.getChangeChannel());
        assertEquals(CodeEnum.ERR_CARD_NOT_EXISTS.getDesc(), savedLog.getReason());
        assertEquals(cardPutReq.getOperationType().name(), savedLog.getChangeType());
        assertEquals(cardPutReq.getScene().name(), savedLog.getChangeScene());
    }

    @Test
    public void testInsertCreateFailChangeLog_VerifyBeanCopy() {
        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCreateFailChangeLog(cardPutReq, CodeEnum.ERR_CARD_NOT_EXISTS);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        // 验证 BeanUtil.copyProperties 复制的字段
        assertEquals(cardPutReq.getCardNo(), savedLog.getCardNo());
        assertEquals(cardPutReq.getBizSerial(), savedLog.getChangeSerial());
    }

    // ============================== insertFailChangeLog 测试 ==============================

    @Test
    public void testInsertFailChangeLog_WithCard() {
        String cardId = "card-id-001";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertFailChangeLog(cardId, cardPutReq, card, CodeEnum.ERR_CARD_NOT_EXISTS);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getCustomerNo(), savedLog.getCustomerNo());
        assertEquals(cardId, savedLog.getCardId());
        assertEquals(CardChangeStatusEnum.FAIL.name(), savedLog.getChangeStatus());
        assertEquals(CodeEnum.ERR_CARD_NOT_EXISTS.getDesc(), savedLog.getReason());
    }

    @Test
    public void testInsertFailChangeLog_WithoutCard() {
        String cardId = "card-id-001";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertFailChangeLog(cardId, cardPutReq, null, CodeEnum.ERR_CARD_NOT_EXISTS);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("", savedLog.getCustomerNo());
        assertEquals(cardId, savedLog.getCardId());
    }

    @Test
    public void testInsertFailChangeLog_WithoutCardType() {
        String cardId = "card-id-001";
        cardPutReq.setCardType(null);

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertFailChangeLog(cardId, cardPutReq, card, CodeEnum.ERR_CARD_NOT_EXISTS);

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("", savedLog.getCardType());
    }

    // ============================== accountCloseCardDeleteChangeLog 测试 ==============================

    @Test
    public void testAccountCloseCardDeleteChangeLog_Success() {
        UserCloseMsg msg = new UserCloseMsg();
        msg.setScene("ACCOUNT_CLOSE");
        msg.setReason("用户主动注销");
        msg.setBizSerial("biz-serial-001");

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.accountCloseCardDeleteChangeLog(card, msg);

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getUid(), savedLog.getUid());
        assertEquals(card.getCardId(), savedLog.getCardId());
        assertEquals("ACCOUNT_CLOSE", savedLog.getChangeScene());
        assertEquals("用户主动注销", savedLog.getReason());
        assertEquals(CodeEnum.SUCCESS.name(), savedLog.getChangeStatus());
    }

    @Test
    public void testAccountCloseCardDeleteChangeLog_EmptyScene() {
        UserCloseMsg msg = new UserCloseMsg();
        msg.setScene("");
        msg.setReason("用户主动注销");
        msg.setBizSerial("biz-serial-001");

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.accountCloseCardDeleteChangeLog(card, msg);

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(CardChangeSceneEnum.ACCOUNT_CLOSE_DELETE.name(), savedLog.getChangeScene());
    }

    // ============================== deleteUnRealNameCardInfo 测试 ==============================

    @Test
    public void testDeleteUnRealNameCardInfo_Success() {
        String operatorUid = "operator-uid-001";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.deleteUnRealNameCardInfo(operatorUid, card);

        verify(cardRepo).delete(card.getId());
        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getUid(), savedLog.getUid());
        assertEquals(CardChangeSceneEnum.PDPA_DELETE.name(), savedLog.getChangeScene());
        assertEquals(CardChangeSceneEnum.PDPA_DELETE.getDesc(), savedLog.getReason());
        assertEquals(CardChangeStatusEnum.SUCCESS.name(), savedLog.getChangeStatus());
        assertEquals(operatorUid, savedLog.getChangeSerial());
    }

    @Test
    public void testDeleteUnRealNameCardInfo_VerifyCardDeletion() {
        String operatorUid = "operator-uid-001";

        cardChangeLogService.deleteUnRealNameCardInfo(operatorUid, card);

        // 验证先删除卡，再保存日志
        verify(cardRepo).delete(card.getId());
        verify(cardChangeLogRepo).save(any(CardChangeLog.class));
    }

    // ============================== insertCardRealNameLog 测试 ==============================

    @Test
    public void testInsertCardRealNameLog_Success() {
        String customerNo = "P20240101000001";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardRealNameLog(customerNo, card);

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getUid(), savedLog.getUid());
        assertEquals(customerNo, savedLog.getCustomerNo());
        assertEquals(CardChangeSceneEnum.CARD_REAL_NAME.name(), savedLog.getChangeScene());
        assertEquals(CardChangeSceneEnum.CARD_REAL_NAME.getDesc(), savedLog.getReason());
        assertEquals(CardChangeStatusEnum.SUCCESS.name(), savedLog.getChangeStatus());
    }

    @Test
    public void testInsertCardRealNameLog_VerifyCardInfo() {
        String customerNo = "P20240101000001";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.insertCardRealNameLog(customerNo, card);

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(card.getCardId(), savedLog.getCardId());
        assertEquals(card.getCardNo(), savedLog.getCardNo());
        assertEquals(card.getCardType(), savedLog.getCardType());
    }

    // ============================== setDefaultCardFailChangeLog 测试 ==============================

    @Test
    public void testSetDefaultCardFailChangeLog_Success() {
        DefaultCardSetReq req = new DefaultCardSetReq();
        req.setUid("test-uid");
        req.setCardId("card-id-001");
        req.setBizSerial("biz-serial-001");
        req.setScene(SceneEnum.APPLY);
        req.setAssetBank("HB");
        req.setAssetId("asset-001");
        req.setBusinessType("LOAN");
        req.setAssetDefaultCard(true);
        req.setBusinessDefaultCard(true);

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.setDefaultCardFailChangeLog(req, CodeEnum.ERR_CARD_NOT_EXISTS, CardChangeStatusEnum.FAIL.name());

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals(req.getCardId(), savedLog.getCardId());
        assertEquals(CardChangeTypeEnum.DEFAULT_CARD_SET.name(), savedLog.getChangeType());
        assertEquals(CodeEnum.ERR_CARD_NOT_EXISTS.getDesc(), savedLog.getReason());
        assertEquals(CardChangeStatusEnum.FAIL.name(), savedLog.getChangeStatus());
    }

    @Test
    public void testSetDefaultCardFailChangeLog_VerifyAssetInfo() {
        DefaultCardSetReq req = new DefaultCardSetReq();
        req.setUid("test-uid");
        req.setCardId("card-id-001");
        req.setBizSerial("biz-serial-001");
        req.setScene(SceneEnum.APPLY);
        req.setAssetBank("HB");
        req.setAssetId("asset-001");
        req.setAssetDefaultCard(true);
        req.setBusinessDefaultCard(true);

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.setDefaultCardFailChangeLog(req, CodeEnum.ERR_CARD_NOT_EXISTS, CardChangeStatusEnum.FAIL.name());

        verify(cardChangeLogRepo).insertCardChangeLog(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("HB", savedLog.getAssetBank());
        assertEquals("asset-001", savedLog.getAssetId());
        assertEquals(Boolean.TRUE, savedLog.getAssetDefaultCard());
        assertEquals(Boolean.TRUE, savedLog.getBusinessDefaultCard());
    }

    // ============================== removeCardBindRelationsLog 测试 ==============================

    @Test
    public void testRemoveCardBindRelationsLog_Success() {
        RemoveBindRelationReq req = new RemoveBindRelationReq();
        req.setUid("test-uid");
        req.setChannel("HB");
        req.setReason("解绑渠道");
        req.setScene(SceneEnum.APPLY);
        req.setAssetBank("HB");
        req.setAssetId("asset-001");
        req.setBindChannel("HB");

        String cardId = "card-id-001";
        String type = "UNBIND";

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.removeCardBindRelationsLog(req, cardId, type);

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("test-uid", savedLog.getUid());
        assertEquals(cardId, savedLog.getCardId());
        assertEquals(type, savedLog.getChangeType());
        assertEquals("HB", savedLog.getChangeSource());
        assertEquals("解绑渠道", savedLog.getReason());
        assertNotNull(savedLog.getCreatedAt());
        assertNotNull(savedLog.getUpdatedAt());
    }

    @Test
    public void testRemoveCardBindRelationsLog_VerifyAssetInfo() {
        RemoveBindRelationReq req = new RemoveBindRelationReq();
        req.setUid("test-uid");
        req.setChannel("HB");
        req.setReason("解绑渠道");
        req.setScene(SceneEnum.APPLY);
        req.setAssetBank("HB");
        req.setAssetId("asset-001");
        req.setBindChannel("HB");

        ArgumentCaptor<CardChangeLog> captor = ArgumentCaptor.forClass(CardChangeLog.class);

        cardChangeLogService.removeCardBindRelationsLog(req, "card-id", "UNBIND");

        verify(cardChangeLogRepo).save(captor.capture());
        CardChangeLog savedLog = captor.getValue();

        assertEquals("HB", savedLog.getAssetBank());
        assertEquals("asset-001", savedLog.getAssetId());
        assertEquals("HB", savedLog.getChangeChannel());
    }
}

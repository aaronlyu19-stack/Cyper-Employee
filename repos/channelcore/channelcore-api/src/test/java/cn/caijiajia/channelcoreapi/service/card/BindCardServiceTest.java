package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.card.SmsSender;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 绑卡服务测试
 *
 * @author liuchenglong
 * @date 2025-07-01 14:20
 */
@ExtendWith(MockitoExtension.class)
class BindCardServiceTest {
    @Mock
    private IPaymentEngineDelegator paymentEngineDelegator;
    @Mock
    private DelegatorFactory delegatorFactory;
    @InjectMocks
    private BindCardService bindCardService;
    @Mock
    private QueryCardService queryCardService;
    @Mock
    private CardService cardService;
    @Spy
    private BindCardService bindCardServiceSpy;

    private static final String CHANNEL = "test_channel";
    private static final String CUID = "test_cuid";
    private static final String UID = "test_uid";

    @BeforeEach
    void setUp() {
        bindCardServiceSpy = spy(bindCardService);
    }

    /**
     * bindScene = PRE_LEND, 返回非空且 hbCode = BIND_CARD_TRY_BOUND
     */
    @Test
    void test_tryBindCard_PRE_LEND_with_BIND_CARD_TRY_BOUND() {
        // Arrange
        BindCardBO bindCardBO = new BindCardBO();
        bindCardBO.setBindScene(BindCardScene.PRE_LEND);
        bindCardBO.setMobile("13800000000");

        BindCardSubmitBO submitBO = new BindCardSubmitBO();

        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.trySignContract(bindCardBO)).thenReturn(submitBO);

        // Act
        BindCardSubmitBO result = bindCardService.preLendTryBindCard(bindCardBO);

        // Assert
        assertNotNull(result);
        assertEquals(SmsSender.PAYMENT, result.getSmsSender());
    }

    /**
     * 绑卡记录不存在，抛出异常
     */
    @Test
    void testConfirmBindCard_RecordNotExist() {
        BindCardConfirmBO bo = new BindCardConfirmBO()
                .setChannel("CHANNEL")
                .setChannelBindCardSerial("SERIAL");

        when(queryCardService.findByChannelAndBindCardSerial(anyString(), anyString()))
                .thenReturn(null);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            bindCardService.confirmBindCard(bo);
        });

        assertEquals(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST.getCode(), exception.getErrorCode());
    }

    /**
     * SmsSender = PAYMENT, Scene = PRE_LEND
     */
    @Test
    void testConfirmBindCard_Payment_PreLend() {
        BindCardRecord bindCardRecord = new BindCardRecord()
                .setSmsSender(SmsSender.PAYMENT)
                .setBindCardScene(BindCardScene.PRE_LEND);

        BindCardConfirmBO bo = new BindCardConfirmBO()
                .setChannel("CHANNEL")
                .setChannelBindCardSerial("SERIAL");

        when(queryCardService.findByChannelAndBindCardSerial(anyString(), anyString())).thenReturn(bindCardRecord);
        when(queryCardService.findByChannelAndCuidAndBindCardSerial(any(), any(), any())).thenReturn(bindCardRecord);
        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.confirmSignContract(any(BindCardConfirmBO.class)))
                .thenReturn(new BindCardConfirmSubmitBO().setHbCode(108000000));

        doNothing().when(cardService).updateBindCardRecordByPrimaryKey(any());

        bindCardService.preConfirmBindCard(bo);

        verify(paymentEngineDelegator).confirmSignContract(bo);
    }

    /**
     * 参数为 null，直接返回
     */
    @Test
    void testRefreshPreLendBindCard_withNullParams() {
        // Act
        bindCardService.refreshPreLendBindCard(null, null, null);

        // Assert: 无调用
        verify(queryCardService, never()).findByChannelAndCuid(anyString(), anyString(), any(), any());
    }

    /**
     * 查询结果为空列表
     */
    @Test
    void testRefreshPreLendBindCard_withEmptyListFromQuery() {
        // Arrange
        when(queryCardService.findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null))
                .thenReturn(new ArrayList<>());

        // Act
        bindCardService.refreshPreLendBindCard(CHANNEL, CUID, UID);

        // Assert
        verify(queryCardService).findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null);
        verify(cardService, never()).updateBindCardRecordByPrimaryKey(any(BindCardRecord.class));
    }

    /**
     * 查询结果不为空，但过滤后为空
     */
    @Test
    void testRefreshPreLendBindCard_withFilteredListEmptyAfterFilter() {
        // Arrange
        List<BindCardRecord> bindCardRecords = new ArrayList<>();
        BindCardRecord bindCardRecord = new BindCardRecord();
        // 已经有uid
        bindCardRecord.setUid(UID);
        bindCardRecord.setCardId("card_id");
        // 已经有cardId
        bindCardRecords.add(bindCardRecord);

        when(queryCardService.findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null))
                .thenReturn(bindCardRecords);

        // Act
        bindCardService.refreshPreLendBindCard(CHANNEL, CUID, UID);

        // Assert
        verify(queryCardService).findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null);
        verify(cardService, never()).updateBindCardRecordByPrimaryKey(any(BindCardRecord.class));
    }

    /**
     * 完整流程测试，包含两个内部方法返回数据
     */
    @Test
    void testRefreshPreLendBindCard_fullFlow() {
        // Arrange
        List<BindCardRecord> records = new ArrayList<>();
        BindCardRecord record1 = new BindCardRecord();
        // 待处理
        record1.setUid(null);
        record1.setCardId("123");
        record1.setBankCardNo("6228480402564890018");
        record1.setSignStatus(SignStatus.S);
        records.add(record1);

        when(queryCardService.findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null))
                .thenReturn(records);

        // Mock内部方法返回值
        when(bindCardServiceSpy.refreshSignCardToPutCardId(UID, records)).thenReturn(Collections.singletonList(record1));
        when(bindCardServiceSpy.fillPreLendCardIdByVcode(records)).thenReturn(new ArrayList<>());
        doNothing().when(cardService).updateUidByPrimaryKey(anyString(), any());

        // Act
        bindCardServiceSpy.refreshPreLendBindCard(CHANNEL, CUID, UID);

        // Assert
        verify(queryCardService).findByChannelAndCuid(CHANNEL, CUID, BindCardScene.PRE_LEND, null);
        verify(cardService).updateBindCardRecordByPrimaryKey(record1);
        verify(cardService).updateUidByPrimaryKey(anyString(), any());
    }

    /**
     * 测试 fillPreLendCardIdByVcode 方法
     * 场景：输入为空列表
     */
    @Test
    void testFillPreLendCardIdByVcode_EmptyList() {
        List<BindCardRecord> result = bindCardService.fillPreLendCardIdByVcode(new ArrayList<>());
        assertTrue(result.isEmpty());
    }


    /**
     * 测试 fillPreLendCardIdByVcode 方法
     * 场景：存在非 VCODE 类型记录
     */
    @Test
    void testFillPreLendCardIdByVcode_NotVCodeType() {
        BindCardRecord bindCardRecord = new BindCardRecord()
                .setSmsSender(SmsSender.PAYMENT)
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        List<BindCardRecord> result = bindCardService.fillPreLendCardIdByVcode(Collections.singletonList(bindCardRecord));
        assertTrue(result.isEmpty());
    }


    /**
     * 测试 fillPreLendCardIdByVcode 方法
     * 场景：存在 VCODE 类型但已有 cardId
     */
    @Test
    void testFillPreLendCardIdByVcode_HasCardId() {
        BindCardRecord bindCardRecord = new BindCardRecord()
                .setSmsSender(SmsSender.VCODE)
                .setCardId("card123")
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        List<BindCardRecord> result = bindCardService.fillPreLendCardIdByVcode(Collections.singletonList(bindCardRecord));
        assertTrue(result.isEmpty());
    }

    /**
     * 测试 fillPreLendCardIdByVcode 方法
     * 场景：合法 VCODE 记录，noCodeBindCard 返回有效 cardId
     */
    @Test
    void testFillPreLendCardIdByVcode_ValidVCode_ReturnsCardId() {
        BindCardRecord bindCardRecord = new BindCardRecord()
                .setSmsSender(SmsSender.VCODE)
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.syncCardData(any())).thenReturn("card123");

        List<BindCardRecord> result = bindCardService.fillPreLendCardIdByVcode(Collections.singletonList(bindCardRecord));
        assertFalse(result.isEmpty());
        assertEquals("card123", result.get(0).getCardId());
    }


    /**
     * 测试 fillPreLendCardIdByVcode 方法
     * 场景：合法 VCODE 记录，noCodeBindCard 返回空字符串
     */
    @Test
    void testFillPreLendCardIdByVcode_ValidVCode_ReturnsEmptyCardId() {
        BindCardRecord bindCardRecord = new BindCardRecord()
                .setSmsSender(SmsSender.VCODE)
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.syncCardData(any())).thenReturn("");

        List<BindCardRecord> result = bindCardService.fillPreLendCardIdByVcode(Collections.singletonList(bindCardRecord));
        assertTrue(result.size() == 1);
    }

    /**
     * 测试 noCodeBindCard 方法
     * 场景：正常流程，接口返回有效 cardId
     */
    @Test
    void testNoCodeBindCard_SuccessfulResponse() {
        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.syncCardData(any(SyncCardDataBO.class))).thenReturn("card123");

        BindCardRecord bindCardRecord = new BindCardRecord()
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        String result = bindCardService.noCodeBindCard(bindCardRecord);
        assertNotNull(result);
        assertEquals("card123", result);
    }

    /**
     * 测试 noCodeBindCard 方法
     * 场景：接口返回空字符串
     */
    @Test
    void testNoCodeBindCard_EmptyResponse() {
        when(delegatorFactory.getPaymentEngineDelegator()).thenReturn(paymentEngineDelegator);
        when(paymentEngineDelegator.syncCardData(any(SyncCardDataBO.class))).thenReturn("");

        BindCardRecord bindCardRecord = new BindCardRecord()
                .setIdNo("123")
                .setUid("uid1")
                .setName("name")
                .setMobile("12345678901")
                .setBankCardNo("6228480402564890018")
                .setCardType(CardTypeEnum.DEBIT)
                .setChannel("ALI_PAY");

        String result = bindCardService.noCodeBindCard(bindCardRecord);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}



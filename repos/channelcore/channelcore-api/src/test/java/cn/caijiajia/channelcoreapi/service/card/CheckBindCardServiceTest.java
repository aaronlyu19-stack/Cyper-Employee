package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.domain.card.BindCardTransBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.payment.PaymentContractBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.payment.IPaymentDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 绑卡校验服务测试
 *
 * @author liuchenglong
 * @date 2025-06-06 12:06
 */
@ExtendWith(MockitoExtension.class)
class CheckBindCardServiceTest {

    @Mock
    private LendRecordService lendRecordService;
    @Mock
    private RepayPlanQueryService repayPlanQueryService;
    @InjectMocks
    private CheckBindCardService checkBindCardService;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private IPaymentDelegator paymentDelegator;
    @Mock
    private IPaymentEngineDelegator paymentEngineDelegator;
    @Mock
    private DelegatorFactory delegatorFactory;

    @Before
    public void setUp() {
        when(delegatorFactory.getDelegator(IPaymentEngineDelegator.class)).thenReturn(paymentEngineDelegator);
    }

    @Test
    void testMatchBindCardAssetBank_Repay_WithLendSerial() {
        // Given
        ApiBusinessTypeEnum businessType = ApiBusinessTypeEnum.API_ASSET;
        BindCardScene bindScene = BindCardScene.REPAY;
        String channel = "testChannel";
        String channelLendSerial = "lend123";

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("order123");

        StageOrderBO orderBO = new StageOrderBO();
        orderBO.setAssetBank("BOC");
        orderBO.setAssetId("ASSET456");

        when(lendRecordService.queryByChannelSerialAndChannel(channel, channelLendSerial)).thenReturn(lendRecord);
        when(repayPlanQueryService.stageOrderQuery(lendRecord.getUid(), lendRecord.getOrderNo(), null)).thenReturn(orderBO);

        // When
        Pair<String, String> result = checkBindCardService.matchBindCardAssetBank(businessType, bindScene, channel, "uid", null, channelLendSerial);

        // Then
        assertNotNull(result);
        assertEquals("BOC", result.getLeft());
        assertEquals("ASSET456", result.getRight());
    }


    @Test
    void testMatchBindCardAssetBank_Repay_OrderBOIsNull() {
        // Given
        ApiBusinessTypeEnum businessType = ApiBusinessTypeEnum.API_ASSET;
        BindCardScene bindScene = BindCardScene.REPAY;
        String channel = "testChannel";
        String channelLendSerial = "lend123";

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid("testUid");
        lendRecord.setOrderNo("order123");

        when(lendRecordService.queryByChannelSerialAndChannel(channel, channelLendSerial)).thenReturn(lendRecord);
        when(repayPlanQueryService.stageOrderQuery(lendRecord.getUid(), lendRecord.getOrderNo(), null)).thenReturn(null);

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () ->
                checkBindCardService.matchBindCardAssetBank(businessType, bindScene, channel, "uid", null, channelLendSerial));
        assertEquals(ResponseEnum.BIND_CARD_SCENE_ERROR.getCode(), exception.getCode());
    }

    @Test
    public void test_BindSceneIsNull_ReturnNull() {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = null;

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertNull(result);
    }

    @Test
    public void test_BindSceneNotLENDOrREPAY_ReturnNull() {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.BIND_CARD;

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertNull(result);
    }

    @Test
    public void test_LEND_ConfigIsNull_ReturnNull() {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        when(channelConfigService.getLendConfig(channel)).thenReturn(null);

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertNull(result);
    }

    @Test
    public void test_REPAY_ConfigIsNull_ReturnNull() {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.REPAY;

        when(channelConfigService.getRepayConfig(channel)).thenReturn(null);

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertNull(result);
    }

    @Test
    public void test_Config_IndicatorIsFalse_ReturnNull() throws Exception {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanBindAssignedPayChannel(Indicator.N);
        lendConfig.setLoanAssignedPayChannelList(Collections.emptyList());

        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertNull(result);
    }

    @Test
    public void test_BindCardTimesZero_ReturnTrue() throws Exception {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanBindAssignedPayChannel(Indicator.Y);
        lendConfig.setLoanAssignedPayChannelList(Lists.newArrayList("ALIPAY"));

        when(delegatorFactory.getDelegator(IPaymentEngineDelegator.class)).thenReturn(paymentEngineDelegator);
        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);
        when(paymentEngineDelegator.queryBindCardTrans(any())).thenReturn(null);

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertTrue(result);
    }

    @Test
    public void test_NoSignedContracts_ReturnTrue() throws Exception {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanBindAssignedPayChannel(Indicator.Y);
        lendConfig.setLoanAssignedPayChannelList(Lists.newArrayList("ALIPAY"));

        when(delegatorFactory.getDelegator(IPaymentEngineDelegator.class)).thenReturn(paymentEngineDelegator);
        when(delegatorFactory.getPaymentDelegator()).thenReturn(paymentDelegator);
        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);
        when(paymentDelegator.querySignContractInfo(uid, bankCardNo)).thenReturn(Collections.emptyList());
        when(paymentEngineDelegator.queryBindCardTrans(any())).thenReturn(Lists.newArrayList(new BindCardTransBO()));

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertTrue(result);
    }

    @Test
    public void test_HasMatchedContract_ReturnFalse() throws Exception {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanBindAssignedPayChannel(Indicator.Y);
        lendConfig.setLoanAssignedPayChannelList(Lists.newArrayList("ALIPAY"));

        PaymentContractBO contract = new PaymentContractBO();
        contract.setThirdPartyChannel("ALIPAY");

        when(delegatorFactory.getDelegator(IPaymentEngineDelegator.class)).thenReturn(paymentEngineDelegator);
        when(delegatorFactory.getPaymentDelegator()).thenReturn(paymentDelegator);
        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);
        when(paymentDelegator.querySignContractInfo(uid, bankCardNo)).thenReturn(Lists.newArrayList(contract));
        when(paymentEngineDelegator.queryBindCardTrans(any())).thenReturn(Lists.newArrayList(new BindCardTransBO()));

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertFalse(result);
    }

    @Test
    public void test_NoMatchedContract_ReturnTrue() throws Exception {
        // Given
        String channel = "testChannel";
        String bankCardNo = "6228480402564890018";
        String uid = "testUid";
        BindCardScene bindScene = BindCardScene.LEND;

        LendConfig lendConfig = new LendConfig();
        lendConfig.setLoanBindAssignedPayChannel(Indicator.Y);
        lendConfig.setLoanAssignedPayChannelList(Lists.newArrayList("ALIPAY"));

        PaymentContractBO contract = new PaymentContractBO();
        contract.setThirdPartyChannel("WECHAT");

        when(delegatorFactory.getDelegator(IPaymentEngineDelegator.class)).thenReturn(paymentEngineDelegator);
        when(delegatorFactory.getPaymentDelegator()).thenReturn(paymentDelegator);
        when(channelConfigService.getLendConfig(channel)).thenReturn(lendConfig);
        when(paymentDelegator.querySignContractInfo(uid, bankCardNo)).thenReturn(Lists.newArrayList(contract));
        when(paymentEngineDelegator.queryBindCardTrans(any())).thenReturn(Lists.newArrayList(new BindCardTransBO()));

        // When
        Boolean result = checkBindCardService.needReBindCardByPayChannel(channel, bankCardNo, uid, bindScene);

        // Then
        assertTrue(result);
    }
}

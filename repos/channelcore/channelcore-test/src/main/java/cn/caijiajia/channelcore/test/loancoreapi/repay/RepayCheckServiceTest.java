package cn.caijiajia.channelcore.test.loancoreapi.repay;

import cn.caijiajia.channelcoreapi.config.*;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.paymentengine.impl.HbPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.IRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.impl.HbRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import cn.caijiajia.channelcoreapi.service.repay.predicates.RepayOrderValidate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepayCheckServiceTest {

    @Mock
    private ChannelApiConfigs mockChannelApiConfigs;
    @Mock
    private DelegatorFactory mockDelegatorFactory;
    @Mock
    private HbRepayFrontDelegator hbRepayFrontDelegator;
    @Mock
    private HbPaymentEngineDelegator hbPaymentEngineDelegator;
    @Mock
    private RepayOrderValidate mockRepayOrderValidate;

    @InjectMocks
    private RepayCheckService repayCheckServiceUnderTest;

    @Test
    void testRepayChanelCheck() {
        // Setup
        final StageOrderBO stageOrderBo = new StageOrderBO();
        stageOrderBo.setUid("uid");
        stageOrderBo.setChannelLoanId("channelLoanId");
        stageOrderBo.setOrderNo("orderNo");
        stageOrderBo.setTotalStage(0);
        stageOrderBo.setOrderStatus(OrderStatus.EXCEED);
        stageOrderBo.setChannel("channel");
        stageOrderBo.setProductCd("productCd");
        stageOrderBo.setAssetBank("assetBank");
        stageOrderBo.setAssetId("assetId");
        stageOrderBo.setOverDueDays(0);
        stageOrderBo.setStagePlanBos(Lists.newArrayList());

        // Configure Configs.getChannelConfig(...).
        final ChannelConfig channelConfig = new ChannelConfig();
        final AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessType(AccessType.AUDIT_CORE);
        accessConfig.setAccessLightList(Arrays.asList("value"));
        accessConfig.setAccessStrategy(Indicator.Y);
        accessConfig.setAccessTimeout(0);
        accessConfig.setNextAccessTimeAfterPass(0);
        accessConfig.setNextAccessTimeAfterReject(0);
        channelConfig.setAccessConfig(accessConfig);
        final CreditConfig creditConfig = new CreditConfig();
        creditConfig.setSupplier("supplier");
        creditConfig.setNextApplyTimeAfterReject(0);
        creditConfig.setCreditResultSmsSend("creditResultSmsSend");
        channelConfig.setCreditConfig(creditConfig);
        final BindCardConfig bindCardConfig = new BindCardConfig();
        bindCardConfig.setCheckVcodeInterval(0);
        bindCardConfig.setPaymentPayChannel("paymentPayChannel");
        bindCardConfig.setSignedAndSendCode(false);
        channelConfig.setBindCardConfig(bindCardConfig);
        final LendConfig lendConfig = new LendConfig();
        lendConfig.setLendStageList(Arrays.asList(0));
        lendConfig.setMinLoanAmount(0);
        lendConfig.setMaxLoanAmount(0);
        lendConfig.setLoanAmountStep(0);
        lendConfig.setProductCode("productCode");
        channelConfig.setLendConfig(lendConfig);
        final RepayConfig repayConfig = new RepayConfig();
        repayConfig.setRepayBindCardImmediately(Indicator.Y);
        repayConfig.setRepaySecondBindCardMode("repaySecondBindCardMode");
        repayConfig.setCanPrepay(Indicator.Y);
        repayConfig.setRepayResultNotifyUrl("RepayResultNotifyUrl");
        repayConfig.setRepayPlanNotifyUrl("RepayPlanNotifyUrl");
        repayConfig.setSupportEarlySettleOnLendingDate(Indicator.Y);
        repayConfig.setSupportEarlySettleOnRepayDate(Indicator.Y);
        repayConfig.setSupportEarlySettleAfterRepayAdvance(Indicator.Y);
        channelConfig.setRepayConfig(repayConfig);
        Map<String, ChannelConfig> channelConfigMap = Maps.newHashMap();
        channelConfigMap.put("channel", channelConfig);
        when(mockChannelApiConfigs.getChannelConfig()).thenReturn(channelConfigMap);

        // Run the test
        final RepayCheckResultBO result = repayCheckServiceUnderTest.repayChanelCheck(stageOrderBo, Arrays.asList(0), repayConfig);

        // Verify the results
        verify(mockRepayOrderValidate).validate(any(RepayCheckOrderBO.class));
    }

    @Test
    void testRefreshRepayCheckOrder() {
        // Setup
        final StageOrderBO stageOrderBo = new StageOrderBO();
        stageOrderBo.setUid("uid");
        stageOrderBo.setChannelLoanId("channelLoanId");
        stageOrderBo.setOrderNo("orderNo");
        stageOrderBo.setTotalStage(0);
        stageOrderBo.setOrderStatus(OrderStatus.EXCEED);
        stageOrderBo.setChannel("channel");
        stageOrderBo.setProductCd("productCd");
        stageOrderBo.setAssetBank("assetBank");
        stageOrderBo.setAssetId("assetId");
        stageOrderBo.setOverDueDays(0);
        stageOrderBo.setStagePlanBos(Lists.newArrayList());

        // Run the test
        final RepayCheckOrderBO result = repayCheckServiceUnderTest.refreshRepayCheckOrder(stageOrderBo, Arrays.asList(0));

        // Verify the results
        assertThat(result).isNotNull();

    }

    @Test
    void testRepayLoanCheck() {
        // Setup
        final StageOrderBO stageOrderBO = new StageOrderBO();
        stageOrderBO.setUid("uid");
        stageOrderBO.setChannelLoanId("channelLoanId");
        stageOrderBO.setOrderNo("orderNo");
        stageOrderBO.setTotalStage(0);
        stageOrderBO.setOrderStatus(OrderStatus.EXCEED);
        stageOrderBO.setChannel("channel");
        stageOrderBO.setProductCd("productCd");
        stageOrderBO.setAssetBank("assetBank");
        stageOrderBO.setAssetId("assetId");
        stageOrderBO.setOverDueDays(0);

        when(mockDelegatorFactory.getDelegator(IRepayFrontDelegator.class)).thenReturn(hbRepayFrontDelegator);
        when(hbRepayFrontDelegator.repayCheck(any(),any())).thenReturn(new RepayCheckResultBO().setCheckResult(true));

        // Run the test
        final RepayCheckResultBO result = repayCheckServiceUnderTest.repayLoanCheck("bizSerial", stageOrderBO);
        // Verify the results
        Assert.assertTrue(result.getCheckResult());
    }

}

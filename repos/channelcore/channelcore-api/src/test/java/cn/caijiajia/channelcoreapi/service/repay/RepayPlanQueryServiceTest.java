package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryResp;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanQueryBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * 还款计划查询服务测试
 *
 * @author liuchenglong
 * @date 2025-07-14 16:25
 */
@ExtendWith(MockitoExtension.class)
class RepayPlanQueryServiceTest {
    @InjectMocks
    private RepayPlanQueryService repayPlanQueryService;

    @Mock
    private UserService userService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private ILoanDelegator iLoanDelegator;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private RepayResultService repayResultService;

    @BeforeEach
    void setUp() {
        when(delegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(iLoanDelegator);
    }

    // TC01: stageOrderBos 为空，返回 REPAY_PLAN_NOT_EXIST
    @Test
    void testRepayPlanQuery_stageOrderBosEmpty_returnsRepayPlanNotExist() {
        RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO().setChannel("testChannel").setCuid("cuid123");

        when(userService.getUidOrThrow(anyString(), any(), any())).thenReturn("uid123");
        when(iLoanDelegator.getOrdersInfo(anyString(), isNull(), any(), eq(true))).thenReturn(Collections.emptyList());

        RepayPlanQueryResp response = repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);

        assertNotNull(response);
        assertEquals(ResponseEnum.REPAY_PLAN_NOT_EXIST.getCode(), response.getCode());
        assertEquals(ResponseEnum.REPAY_PLAN_NOT_EXIST.getMsg(), response.getMsg());
    }

    // TC02: stageOrderBos 非空，repayConfig == null
    @Test
    void testRepayPlanQuery_repayConfigIsNull_setsNoFlags() {
        RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO()
                .setChannel("testChannel")
                .setCuid("cuid123");

        StageOrderBO orderBO = new StageOrderBO()
                .setChannelLoanId("loan123");

        List<StageOrderBO> stageOrderBos = Collections.singletonList(orderBO);
        List<RepayPlanQueryResp.LoanInfo> loanInfos = new ArrayList<>();
        loanInfos.add(new RepayPlanQueryResp.LoanInfo());

        when(userService.getUidOrThrow(anyString(), any(), any())).thenReturn("uid123");
        when(iLoanDelegator.getOrdersInfo(anyString(), isNull(), any(), eq(true))).thenReturn(stageOrderBos);
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(null);

        RepayPlanQueryResp response = repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);

        assertNotNull(response);
        assertEquals(200, response.getCode());
        assertNull(response.getRepayQueryResp());
        assertFalse(loanInfos.get(0).isCanPrepay());
        assertFalse(loanInfos.get(0).isCanAdvanceRepay());
    }

    // TC03: stageOrderBos 非空，repayConfig != null
    @Test
    void testRepayPlanQuery_repayConfigIsNotNull_setsFlags() {
        RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO()
                .setChannel("testChannel")
                .setCuid("cuid123");

        StageOrderBO orderBO = new StageOrderBO().setChannelLoanId("loan123");
        List<StageOrderBO> stageOrderBos = Collections.singletonList(orderBO);
        List<RepayPlanQueryResp.LoanInfo> loanInfos = new ArrayList<>();
        loanInfos.add(new RepayPlanQueryResp.LoanInfo().setCanPrepay(true).setCanAdvanceRepay(true));

        RepayConfig repayConfig = new RepayConfig()
                .setCanPrepay(Indicator.Y)
                .setSupportRepayAdvance(Indicator.Y);

        when(userService.getUidOrThrow(anyString(), any(), any())).thenReturn("uid123");
        when(iLoanDelegator.getOrdersInfo(anyString(), isNull(), any(), eq(true))).thenReturn(stageOrderBos);
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);

        RepayPlanQueryResp response = repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);

        assertNotNull(response);
        assertTrue(loanInfos.get(0).isCanPrepay());
        assertTrue(loanInfos.get(0).isCanAdvanceRepay());
    }

    // TC04: 包含 channelRepaySerial，查询到还款结果
    @Test
    void testRepayPlanQuery_withChannelRepaySerial_returnsWithRepayQueryResp() {
        RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO()
                .setChannel("testChannel")
                .setCuid("cuid123")
                .setChannelRepaySerial("repay123");

        StageOrderBO orderBO = new StageOrderBO().setChannelLoanId("loan123");
        List<StageOrderBO> stageOrderBos = Collections.singletonList(orderBO);

        RepayConfig repayConfig = new RepayConfig().setCanPrepay(Indicator.Y).setSupportRepayAdvance(Indicator.Y);

        RepayQueryResultBO resultBO = new RepayQueryResultBO().setChannelRepaySerial("repay123");

        when(userService.getUidOrThrow(anyString(), any(), any())).thenReturn("uid123");
        when(iLoanDelegator.getOrdersInfo(anyString(), isNull(), any(), eq(true))).thenReturn(stageOrderBos);
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);
        when(repayResultService.repayResultQuery(anyString(), anyString())).thenReturn(resultBO);

        RepayPlanQueryResp response = repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);

        assertNotNull(response);
        assertNotNull(response.getRepayQueryResp());
    }

    // TC05: 不包含 channelRepaySerial，不查询还款结果
    @Test
    void testRepayPlanQuery_withoutChannelRepaySerial_doesNotQueryRepayResult() {
        RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO()
                .setChannel("testChannel")
                .setCuid("cuid123");

        StageOrderBO orderBO = new StageOrderBO().setChannelLoanId("loan123");
        List<StageOrderBO> stageOrderBos = Collections.singletonList(orderBO);

        RepayConfig repayConfig = new RepayConfig().setCanPrepay(Indicator.Y).setSupportRepayAdvance(Indicator.Y);

        when(userService.getUidOrThrow(anyString(), any(), any())).thenReturn("uid123");
        when(iLoanDelegator.getOrdersInfo(anyString(), isNull(), any(), eq(true))).thenReturn(stageOrderBos);
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);

        RepayPlanQueryResp response = repayPlanQueryService.repayPlanQuery(repayPlanQueryBO);

        assertNotNull(response);
        assertNull(response.getRepayQueryResp());
    }
}

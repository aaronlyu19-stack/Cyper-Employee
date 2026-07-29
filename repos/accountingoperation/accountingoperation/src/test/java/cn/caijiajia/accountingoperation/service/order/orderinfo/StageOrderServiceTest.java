package cn.caijiajia.accountingoperation.service.order.orderinfo;

import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.constants.CommonGrayEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.feecalculator.common.constant.SettlementCalculationMethod;
import cn.caijiajia.loan.common.Coupon;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.AheadRepayDayReduceFeeType;
import cn.caijiajia.loan.common.constants.CouponTypeEnum;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.resp.order.StageOrderSnapshotResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStageOrderExtendBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.bo.subloan.SubLoanOrderBo;
import cn.caijiajia.loanutil.bo.subloan.SubLoanPlanBo;
import cn.caijiajia.loanutil.enums.Indicator;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class StageOrderServiceTest {

    @InjectMocks
    private StageOrderService stageOrderService;

    @Mock
    private BankGatewayProxyService bankGatewayProxyService;

    @Mock
    private Configs configs;

    @Mock
    private LoanFeignClientProxy loanFeignClientProxy;

    @Test
    public void testGetOrderDetail() {
        // Setup
        // Configure Configs.getNotQueryLimitSwitch(...).
        final CommonGraySwitchConfigBo commonGraySwitchConfigBo = new CommonGraySwitchConfigBo();
        commonGraySwitchConfigBo.setCommonGrayFlag(CommonGrayEnum.TRUE);
        commonGraySwitchConfigBo.setGrayUidPrefixList(Arrays.asList("value"));
        when(configs.getNotQueryLimitSwitch()).thenReturn(commonGraySwitchConfigBo);

        // Configure LoanFeignClientProxy.getOrdersInfo(...).
        final StageOrdersResp stageOrdersResp = new StageOrdersResp();
         when(loanFeignClientProxy.getOrdersInfo("uid", Arrays.asList("value"), Arrays.asList("value"), Arrays.asList("value"), false, false, false)).thenReturn(stageOrdersResp);

        // Configure LoanFeignClientProxy.getOrdersInfo(...).
        final StageOrdersResp stageOrdersResp1 = new StageOrdersResp();
        when(loanFeignClientProxy.getOrdersInfo("uid", Arrays.asList("value"), Arrays.asList("value"), Arrays.asList("value"), false, false)).thenReturn(stageOrdersResp1);

        // Configure BankGatewayProxyService.getStageOrder(...).
        final BankStageOrderBo bankStageOrderBo = new BankStageOrderBo();
        when(bankGatewayProxyService.getStageOrder(any(GetStageOrderReq.class))).thenReturn(bankStageOrderBo);

        // Run the test
        final String result = stageOrderService.getOrderDetail("orderNo");

        // Verify the results
        assertNotNull(result);
    }
}
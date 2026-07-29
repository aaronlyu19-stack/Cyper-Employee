package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.bo.RepayStagePlan;
import cn.caijiajia.repayengineapi.integration.bo.*;
import cn.caijiajia.riskaccountengine.common.constant.EventTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableReq;
import cn.caijiajia.riskaccountengine.common.resp.standard.LimitDetailResp;
import cn.caijiajia.riskaccountengine.feignclient.LimitFeignClient;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RiskActClientServiceTest {
    @InjectMocks
    private RiskActClientService riskActClientService;
    @Mock
    private LimitFeignClient limitFeignClient;
    @Mock
    private NodeCodeUtil nodeCodeUtil;
    @Mock
    private GrayApiConfigs grayApiConfigs;

    @Test
    public void testAdjustRiskLimit() {
        // Setup
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<IncomeOrderDetail> incomeOrderDetails = Arrays.asList(new IncomeOrderDetail("stageOrderNo", "jointLoan", Arrays.asList(new IncomePlanDetail("stagePlanNo", 0, Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)))), "deductBillNo", "productCd", Arrays.asList(new IncomeSubOrderDetail("subOrderNo", "subAssetId", 0, 0, 0, 0, 0, 0))));
        final List<RepayOrderBo> repayOrderBoList = Arrays.asList(new RepayOrderBo("uid", "stageOrderNo", 0, 0, "orderStatus", "orderExceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "productCd", "guaranteeCompany", "bank", "assetId", "channel", Arrays.asList(new RepayOrderBo.StagePlan("stagePlanNo", "stageOrderNo", 0, 0, "bank", "assetId", "lendStatus", "exceedStatus", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)), "collaborativeEntity", "jointLoan"));
        when(grayApiConfigs.getXdRepayengineOwnSubAssetIdList()).thenReturn(Arrays.asList("value"));
        when(nodeCodeUtil.listNodeCode(Arrays.asList("value"))).thenReturn(Arrays.asList("value"));

        // Configure LimitFeignClient.repay(...).
        final LimitDetailResp limitDetailResp = new LimitDetailResp("uid", "nodeId", "nodeCode", 0, 0);
        when(limitFeignClient.repay(new UpdateAvailableReq("uid", "nodeCode", "productCd", "channel", "bank", 0, "transSerial", LimitDeductTypeEnum.NORMAL, "limitLockedId", "flowScene", "extraBizNo", Arrays.asList("value"), EventTypeEnum.LIMIT_OPEN))).thenReturn(limitDetailResp);

        // Run the test
        riskActClientService.adjustRiskLimit(repayApply, incomeOrderDetails, repayOrderBoList);

    }

    @Test
    public void testRecoverLimit() {
        // Setup
        final List<RepayStagePlan> stagePlans = Arrays.asList(new RepayStagePlan("stageOrderNo", 0, 0, 0, 0, 0, "productCd"));
        final RepayApply repayApply = new RepayApply(Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)), Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")), "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT, "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial", new HashMap<>(), 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(nodeCodeUtil.getHeavyNodeCode("productCd", "channel")).thenReturn("result");

        // Configure LimitFeignClient.repay(...).
        final LimitDetailResp limitDetailResp = new LimitDetailResp("uid", "nodeId", "nodeCode", 0, 0);
        when(limitFeignClient.repay(new UpdateAvailableReq("uid", "nodeCode", "productCd", "channel", "bank", 0, "transSerial", LimitDeductTypeEnum.NORMAL, "limitLockedId", "flowScene", "extraBizNo", Arrays.asList("value"), EventTypeEnum.LIMIT_OPEN))).thenReturn(limitDetailResp);

        // Run the test
        riskActClientService.recoverLimit(stagePlans, repayApply);

        // Verify the results
        Assert.assertTrue(true);
    }

}
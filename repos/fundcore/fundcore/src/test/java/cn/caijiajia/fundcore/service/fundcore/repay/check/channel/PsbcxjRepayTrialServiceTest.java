package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class PsbcxjRepayTrialServiceTest extends BaseMockTest {

    @InjectMocks
    private PsbcxjRepayTrialService service;
    @Mock
    private IObtainDataService obtainDataService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testGetRepayTrial() {
        String stageOrderNo = "test";
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("fund");

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .resultMap(resultMap)
                .uid(stageOrder.getUid())
                .repayReq(RepayReq.builder().uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .build();
        JSONObject obtainData = new JSONObject();
        RepayTrialResp repayTrialResp = RepayTrialResp.builder().build();
//        when(obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo)).thenReturn(obtainData);
        when(stageOrderService.getStageOrderByStageOrderNo(stageOrderNo)).thenReturn(stageOrder);
        when(fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class))
                .thenReturn(repayTrialResp);

        service.getRepayTrial(stageOrderNo);

        Mockito.verify(stageOrderService,times(1)).getStageOrderByStageOrderNo(stageOrderNo);


    }

    @Test
    public void testGetBank() {
        BankEnum bank = service.getBank();
        Assert.assertEquals(bank,BankEnum.PSBCXJ);
    }

    @Test
    public void testTGetRepayTrial() {
        StageOrder stageOrder = new StageOrder();
        List<RepayPlanStoreResult.RepayPlan> fundPlans = Lists.newArrayList();

        RepayPlanStoreResult.RepayPlan plan_01 = RepayPlanStoreResult.RepayPlan.builder()
                .currentStatus(BankPlanStatusEnum.LENDING)
                .remainAmount(2).build();
        RepayPlanStoreResult.RepayPlan plan_02 = RepayPlanStoreResult.RepayPlan.builder()
                .currentStatus(BankPlanStatusEnum.OVERDUE)
                .remainAmount(2).build();
        fundPlans.add(plan_01);
        fundPlans.add(plan_02);

        Integer repayTrial = service.getRepayTrial(stageOrder, fundPlans);
        Assert.assertEquals(repayTrial.intValue(),4);

        List<RepayPlanStoreResult.RepayPlan> fundPlans1 = Lists.newArrayList();
        Integer repayTrial1 = service.getRepayTrial(stageOrder, fundPlans1);
        Assert.assertEquals(repayTrial1.intValue(),0);
    }
}
package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class ZafrBankRepayTrialSericeImplTest extends BaseMockTest {

    @InjectMocks
    ZafrBankRepayTrialSericeImpl serice;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private IRepayService repayService;
    @Mock
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;

    @Test
    public void getPaymentQuery() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("ZYXFBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(repayService.repayQuery(any())).thenReturn(result);


        serice.getPaymentQuery(commonRepayTrialReq);
    }

    @Test
    public void getPaymentQuery2() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        Map<String, Object> ext = new HashMap<>();
        ext.put("repayBizSerial", "11111");
        commonRepayTrialReq.setExt(ext);
        commonRepayTrialReq.setOrderNo("CH111");

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("ZYXFBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        TransLog transLog = new TransLog();
        when(transLogService.selectRepayTransLogByBizSerial(anyString(), anyString())).thenReturn(transLog);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setStageRepayAmount(100);
        repayStagePlan.setStageNo(1);
        repayStagePlan.setRepaidPrinciple(new BigDecimal(100));
        repayStagePlan.setRepaidInterest(BigDecimal.ZERO);
        repayStagePlan.setRepaidFee(BigDecimal.ZERO);
        repayStagePlan.setRepaidPenalty(BigDecimal.ZERO);
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        repayStagePlan.setPremium(BigDecimal.ZERO);
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        result.setRepayAmount(100L);
        when(repayService.repayQuery(any())).thenReturn(result);


        serice.getPaymentQuery(commonRepayTrialReq);
    }

    @Test
    public void getPaymentQuery3() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setBank("ZYXFBANK");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setTrialAmount(50);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("ZYXFBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setStatus(StatusEnum.SUCCESS);
        repayTrialResp.setTrialAmount(new BigDecimal(50));
        repayTrialResp.setTotalAmt(new BigDecimal(50));
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(50);
        BankStagePlanBo.BalanceItem balanceItem1 = new BankStagePlanBo.BalanceItem();
        balanceItem1.setType(ComponentsEnum.FEE.name());
        balanceItem1.setAmount(0);
        BankStagePlanBo.BalanceItem balanceItem2 = new BankStagePlanBo.BalanceItem();
        balanceItem2.setType(ComponentsEnum.INTEREST.name());
        balanceItem2.setAmount(0);
        BankStagePlanBo.BalanceItem balanceItem3 = new BankStagePlanBo.BalanceItem();
        balanceItem3.setType(ComponentsEnum.WARRANTY_FEE.name());
        balanceItem3.setAmount(0);
        repayPlan.setRealComponents(Arrays.asList(balanceItem,balanceItem1,balanceItem2,balanceItem3));
        repayPlan.setComponents(Arrays.asList(balanceItem,balanceItem1,balanceItem2,balanceItem3));
        repayPlan.setTotalAmount(100);
        Map<String, Object> plans = new HashMap<>();
        plans.put("plans", JSON.toJSONString(Arrays.asList(repayPlan)));
        repayTrialResp.setExtraParam(plans);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(repayTrialResp);

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);
        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        serice.getPaymentQuery(commonRepayTrialReq);
    }
    @Test
    public void getPaymentQuery4() {
        CommonRepayTrialReq commonRepayTrialReq = new CommonRepayTrialReq();
        commonRepayTrialReq.setOrderNo("CH111");
        commonRepayTrialReq.setBank("ZYXFBANK");
        commonRepayTrialReq.setStageNoList(Arrays.asList(1));
        commonRepayTrialReq.setTrialAmount(100);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setLoanReceiptNo("CH111");
        stageOrder.setFund("ZYXFBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setStatus(StatusEnum.SUCCESS);
        repayTrialResp.setTrialAmount(new BigDecimal(50));
        repayTrialResp.setTotalAmt(new BigDecimal(50));
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        BankStagePlanBo.BalanceItem balanceItem1 = new BankStagePlanBo.BalanceItem();
        balanceItem1.setType(ComponentsEnum.FEE.name());
        balanceItem1.setAmount(0);
        BankStagePlanBo.BalanceItem balanceItem2 = new BankStagePlanBo.BalanceItem();
        balanceItem2.setType(ComponentsEnum.INTEREST.name());
        balanceItem2.setAmount(0);
        BankStagePlanBo.BalanceItem balanceItem3 = new BankStagePlanBo.BalanceItem();
        balanceItem3.setType(ComponentsEnum.WARRANTY_FEE.name());
        balanceItem3.setAmount(0);
        repayPlan.setRealComponents(Arrays.asList(balanceItem,balanceItem1,balanceItem2,balanceItem3));
        repayPlan.setComponents(Arrays.asList(balanceItem,balanceItem1,balanceItem2,balanceItem3));
        repayPlan.setTotalAmount(100);
        Map<String, Object> plans = new HashMap<>();
        plans.put("plans", JSON.toJSONString(Arrays.asList(repayPlan)));
        repayTrialResp.setExtraParam(plans);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(repayTrialResp);

        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
        assetPlans.add(repayPlan);
        repayPlanStoreResult.setPlans(assetPlans);
        when(zyxfbankOrderQueryService.getRepayPlanStoreResult(any())).thenReturn(repayPlanStoreResult);

        serice.getPaymentQuery(commonRepayTrialReq);
    }
}
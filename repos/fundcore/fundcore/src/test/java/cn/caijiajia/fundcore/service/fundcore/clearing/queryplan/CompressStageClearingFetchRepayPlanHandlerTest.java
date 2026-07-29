package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CompressStageClearingFetchRepayPlanHandlerTest extends BaseMockTest {

    @InjectMocks
    CompressStageClearingFetchRepayPlanHandler service;
    @Mock
    private IObtainDataService obtainDataService;
    @Mock
    private ObtainUserInfoService obtainUserInfoService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    protected SequenceUtil sequenceUtil;

    @Test
    public void queryAssetRepayPlan() {
        ClearingQueryAssetPlanContext context = new ClearingQueryAssetPlanContext();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        context.setStageOrder(stageOrder);
        context.setUid("Ch11");
        context.setBank("SRCBANK");

        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);
        when(creditInfoService.obtainFundOpenId(any())).thenReturn("CH111");
        UserApplyInfoResp userInfo = new UserApplyInfoResp();
        when(obtainUserInfoService.getUserInfo(anyString())).thenReturn(userInfo);
        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        when(sequenceUtil.getSeqNo(anyString(),any())).thenReturn("CH1111");
        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setStatus(StatusEnum.SUCCESS);
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(1);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        repayPlanStoreResult.setPlans(Arrays.asList(repayPlan));
        when(fundGatewayAdaptor.sendMsg(anyString(),any(),anyString(),any())).thenReturn(repayPlanStoreResult);
        service.queryAssetRepayPlan(context);
    }

    @Test
    public void queryAssetRepayPlan2() {
        ClearingQueryAssetPlanContext context = new ClearingQueryAssetPlanContext();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        context.setStageOrder(stageOrder);
        context.setUid("Ch11");
        context.setBank("SRCBANK");

        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        when(creditInfoService.queryCreditInfo(anyString(), anyString())).thenReturn(creditInfo);
        when(creditInfoService.obtainFundOpenId(any())).thenReturn("CH111");
        UserApplyInfoResp userInfo = new UserApplyInfoResp();
        when(obtainUserInfoService.getUserInfo(anyString())).thenReturn(userInfo);
        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setTotalStage(3);
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        stagePlan1.setTotalStage(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan,stagePlan1));

        when(sequenceUtil.getSeqNo(anyString(),any())).thenReturn("CH1111");
        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setStatus(StatusEnum.SUCCESS);
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(1);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        repayPlanStoreResult.setPlans(Arrays.asList(repayPlan));
        when(fundGatewayAdaptor.sendMsg(anyString(),any(),anyString(),any())).thenReturn(repayPlanStoreResult);
        service.queryAssetRepayPlan(context);
    }

}
package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class TrustRepayPlanHandlerTest extends BaseMockTest {

    @InjectMocks
    TrustRepayPlanHandler service;

    @Test
    public void queryAssetRepayPlan2() {
        ClearingQueryAssetPlanContext context = new ClearingQueryAssetPlanContext();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setStageOrderNo("CH111");
        RepayReq repayReq = new RepayReq();
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setStage(1);
        stagePlans.add(stagePlanBo);
        repayReq.setStagePlans(stagePlans);
        context.setStageOrder(stageOrder);
        context.setUid("Ch11");
        context.setBank("SRCBANK");
        context.setRepayReq(repayReq);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        service.stagePlan2AssetPlan(Arrays.asList(stagePlan, stagePlan1), context);
    }
}
package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CommonRepaySuccessProcessorTest extends BaseMockTest {

    @InjectMocks
    CommonRepaySuccessBuilder service;
    @Mock
    ClearingCheckHelper clearingCheckHelper;
    @Mock
    ClearingCommonService clearingCommonService;
    @Mock
    ClearingConfigs clearingConfigs;

    @Test
    public void buildRepayPlanItemBo() {

        when(clearingCheckHelper.checkEarlyRepay(any(), any(), any())).thenReturn(true);

        TransLog transLog = new TransLog();
        transLog.setBeginStage(1);
        transLog.setEndStage(3);
        when(transLogService.findTransLogByBizSerial(anyString())).thenReturn(transLog);
        ClearingRepaySuccessBuilder.BuildItemBo buildItemBo = new ClearingRepaySuccessBuilder.BuildItemBo();
        RepayTransBo repayTransBo = new RepayTransBo();
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("1", 1);
        repayTransBo.setResultMap(resultMap);
        RepayReq repayreq = new RepayReq();
        repayreq.setBizSerial("CH111");
        repayTransBo.setRepayReq(repayreq);
        buildItemBo.setRepayTransBo(repayTransBo);
        Map<Integer, RepayPlanItemBo> currRepayMap = new HashMap<>();
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setVersion(0);
        itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
        itemBo.setFund("SRCBANK");
        currRepayMap.put(1, itemBo);
        buildItemBo.setOriRepayPlanItemMap(currRepayMap);
        buildItemBo.setOnline(true);
        Map<Integer, StagePlan> stagePlanMap = new HashMap<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlanMap.put(1, stagePlan);
        buildItemBo.setStagePlanMap(stagePlanMap);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        buildItemBo.setStageOrder(stageOrder);

        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        when(clearingCommonService.listAssetPlan(any())).thenReturn(Arrays.asList(repayPlan));

        when(clearingConfigs.getFundSubAccountBanks()).thenReturn(Arrays.asList("SRCBANK"));
        service.buildRepayPlanItemBo(buildItemBo);
    }

}
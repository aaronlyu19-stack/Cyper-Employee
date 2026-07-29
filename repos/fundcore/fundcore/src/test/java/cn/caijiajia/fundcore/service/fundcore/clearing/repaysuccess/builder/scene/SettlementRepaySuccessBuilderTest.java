package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilder;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class SettlementRepaySuccessBuilderTest extends BaseMockTest {

    @InjectMocks
    SettlementRepaySuccessBuilder service;
    @Mock
    ClearingCheckHelper clearingCheckHelper;

    @Test
    public void buildItem() {

        when(clearingCheckHelper.checkEarlyRepay(any(),any(),any())).thenReturn(true);
        when(clearingCheckHelper.supportInterfaceSettlement(any())).thenReturn(true);
        RepayPlanStoreResult.RepayPlan assetPlan = new RepayPlanStoreResult.RepayPlan();
        assetPlan.setPrincipal(100);
        assetPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        assetPlan.setRealComponents(Arrays.asList(balanceItem));
        ClearingRepaySuccessBuilder.BuildItemBo buildItemBo = new ClearingRepaySuccessBuilder.BuildItemBo();
        RepayTransBo repayTransBo = new RepayTransBo();
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put("1", 1);
        repayTransBo.setResultMap(resultMap);
        buildItemBo.setRepayTransBo(repayTransBo);
        Map<Integer, RepayPlanItemBo> currRepayMap = new HashMap<>();
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setVersion(0);
        itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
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
        service.buildItem(assetPlan, buildItemBo);
    }
}
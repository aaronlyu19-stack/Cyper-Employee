package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import org.junit.Test;
import org.mockito.InjectMocks;

public class TrustRepaySuccessBuilderTest extends BaseMockTest {

    @InjectMocks
    TrustRepaySuccessBuilder service;

    @Test
    public void buildDueAmount() {
        RepayPlanStoreResult.RepayPlan assetPlan = new RepayPlanStoreResult.RepayPlan();
        assetPlan.setBreachEarlySettle(1);
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        itemBo.setStageNo(1);
        itemBo.setVersion(0);
        itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
        itemBo.setDueReduAmount(1);
        service.buildDueAmount(itemBo, assetPlan);
    }
}
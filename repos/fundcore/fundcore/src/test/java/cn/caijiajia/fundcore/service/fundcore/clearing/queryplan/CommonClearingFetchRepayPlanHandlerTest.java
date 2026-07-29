package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
//@Ignore
public class CommonClearingFetchRepayPlanHandlerTest extends BaseTest {

    @Autowired
    CommonClearingFetchRepayPlanHandler service;

    @Test
    public void queryAssetRepayPlan() {
        ClearingQueryAssetPlanContext context = new ClearingQueryAssetPlanContext();
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("ORANGEFUND");
        stageOrder.setStageOrderNo("CH20250106T92968");
        context.setStageOrder(stageOrder);
        context.setUid("c27f0a7a-2e30-42b7-9b25-7038335352ae");
        stageOrder.setUid(context.getUid());
        DbKeyThreadlocalStore.setBankThreadLocal(stageOrder.getFund());
        context.setBank(stageOrder.getFund());
        service.queryAssetRepayPlan(context);
    }
}
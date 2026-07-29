package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class FixRepayPlan2SnapshotFixerTest extends BaseTest {

    @Autowired
    private FixRepayPlan2SnapshotFixer fixRepayPlan2SnapshotFixer;

    @Test
    public void testFix() {

        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("BQDBANK");
        bizData.setStageOrderNo("BL202201041000122");
        bizData.setStageNo("2");
        bizData.setScene("FIX_PLAN_2_SNAPSHOT");
        bizData.setExtraParams("SETTLEMENT_BACK");
        context.setBizData(bizData);
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        fixRepayPlan2SnapshotFixer.fix(context);
    }
}
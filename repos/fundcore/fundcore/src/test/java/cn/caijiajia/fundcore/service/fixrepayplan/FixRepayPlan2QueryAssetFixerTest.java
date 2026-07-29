package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

//@Ignore
public class FixRepayPlan2QueryAssetFixerTest extends BaseTest {

    @Autowired
    private FixRepayPlan2QueryAssetFixer fixer;

    @Test
    public void testFix() {
        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("ORANGEFUND");
        bizData.setStageOrderNo("CH20250106T92968");
        bizData.setStageNo("2");
        bizData.setScene("FIX_BENEFIT_PLAN");
        bizData.setExtraParams("");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixer.fix(context);
    }
}

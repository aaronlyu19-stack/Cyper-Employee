package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;

import javax.annotation.Resource;

@Ignore
public class FixStockProofFixerTest extends BaseTest {

    @Resource
    private FixStockProofFixer fixStockProofFixer;

    @Test
    public void testFix() {
        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq fixRepayPlanReq = new CommFixRepayPlanReq();
        fixRepayPlanReq.setStageOrderNo("CH202307281000034");
        fixRepayPlanReq.setExtraParams("FIX_COMPENSATION");
        fixRepayPlanReq.setBank("SYXJ");
        fixRepayPlanReq.setStageNo("1");
        context.setBizData(fixRepayPlanReq);
        DbKeyThreadlocalStore.setBankThreadLocal(fixRepayPlanReq.getBank());
        fixStockProofFixer.fix(context);

    }
}

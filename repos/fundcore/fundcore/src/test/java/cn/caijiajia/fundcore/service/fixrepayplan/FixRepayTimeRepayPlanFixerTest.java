package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FixRepayTimeRepayPlanFixerTest extends BaseTest {


    @Autowired
    private FixRepayTimeRepayPlanFixer fixer;

    @Test

    public void testFix() {
        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("ZBBANK");
        bizData.setStageOrderNo("CH202305231000001");
        bizData.setStageNo("1");
        bizData.setScene("FIX_BENEFIT_PLAN");
        bizData.setExtraParams(",,,,0");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixer.fix(context);
    }
}

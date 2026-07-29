package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FixDueEqActualRepayPlanFixerTest extends BaseTest {

    @Autowired
    private FixDueEqActualRepayPlanFixer fixer;


    @Test
    public void testFix() {
        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("ZYXFBANKV4");
        bizData.setStageOrderNo("CH202301051000033");
        bizData.setStageNo("1");
        bizData.setScene(FixRepayPlanScene.FIX_DUE_EQ_ACTUAL.name());
        bizData.setExtraParams("");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixer.fix(context);
    }
}

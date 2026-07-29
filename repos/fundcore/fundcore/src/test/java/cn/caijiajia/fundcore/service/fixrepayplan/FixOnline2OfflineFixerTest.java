package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FixOnline2OfflineFixerTest extends BaseTest {

    @Autowired
    private FixOnline2OfflineFixer fixer;

    @Test
    public void testFix() {

        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("ZYXFBANKV4");
        bizData.setStageOrderNo("1e3d9a5a-3514-4d53-ba4f-e7a488229524");
        bizData.setStageNo("0");
        bizData.setScene("FIX_BENEFIT_PLAN");
        bizData.setExtraParams("");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixer.fix(context);

    }
}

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
public class FixContractReUploadFixerTest extends BaseTest {

    @Autowired
    private FixContractReUploadFixer fixer;

    @Test
    public void testFix() {

        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("HTBANK");
        bizData.setStageOrderNo("AS202305301000014");
        bizData.setStageNo("0");
        bizData.setScene("FIX_BENEFIT_PLAN");
        bizData.setExtraParams("htyh_grwtdbht");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixer.fix(context);


    }
}

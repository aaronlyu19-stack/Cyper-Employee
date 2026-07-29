package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

@Ignore
public class FixRestoreRepayPlanFixerTest extends BaseTest {

    @Autowired
    private FixRestoreRepayPlanFixer fixRestoreRepayPlanFixer;

    @Test
    public void testFix() {

        FixRepayPlanContext<CommFixRepayPlanReq> context = new FixRepayPlanContext<>();
        CommFixRepayPlanReq bizData = new CommFixRepayPlanReq();
        bizData.setBank("ZYXFBANKV4");
        bizData.setStageOrderNo("CH202301051000033");
        bizData.setStageNo("2");
        bizData.setScene(FixRepayPlanScene.FIX_RESTORE_PLAN.name());
        bizData.setExtraParams("");
        DbKeyThreadlocalStore.setBankThreadLocal(bizData.getBank());
        context.setBizData(bizData);
        fixRestoreRepayPlanFixer.fix(context);
    }
}

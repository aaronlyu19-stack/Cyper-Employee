package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
@Ignore
public class FixRepayChannelRepayPlanFixerTest extends BaseTest {

    @Autowired
    private RepayPlanFixerFactory repayPlanFixerFactory;

    @Test
    public void testFix() {
        FixRepayPlanBo fixRepayPlanBo = new FixRepayPlanBo();
        fixRepayPlanBo.setBank("HTBANK");
        fixRepayPlanBo.setOrderNos(Arrays.asList("CH202303271000034"));
        fixRepayPlanBo.setFixRepayPlanScene(FixRepayPlanScene.REPAY_CHANNEL_REPAY);
        DbKeyThreadlocalStore.setBankThreadLocal(fixRepayPlanBo.getBank());
        FixRepayPlanContext context = new FixRepayPlanContext();
        BeanUtils.copyProperties(fixRepayPlanBo, context);
        context.setBizData(fixRepayPlanBo);
        repayPlanFixerFactory.findFixer(context).fix(context);
    }
}

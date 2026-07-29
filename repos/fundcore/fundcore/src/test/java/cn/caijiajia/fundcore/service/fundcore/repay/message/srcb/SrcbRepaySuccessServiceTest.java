package cn.caijiajia.fundcore.service.fundcore.repay.message.srcb;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.hutool.core.date.DateUnit;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class SrcbRepaySuccessServiceTest extends BaseTest {

    @Autowired
    private SrcbRepaySuccessService srcbRepaySuccessService;

    @Test
    public void testNewPipelineTask() {
        DbKeyThreadlocalStore.setBankThreadLocal("SRCBANK");
        StagePlan stagePlan = new StagePlan();
        stagePlan.setHbRepaidTime(DateUtils.stringToDate("2022-12-26", DateStyle.YYYY_MM_DD));
        stagePlan.setStageOrderNo("CH20230103T11577");
        stagePlan.setStageNo(3);
        srcbRepaySuccessService.newPipelineTask(stagePlan);

    }
}

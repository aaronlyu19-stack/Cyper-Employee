package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FundStandBenefitPlanFileSyncHandlerTest extends BaseTest {

    @Autowired
    private FundStandBenefitPlanFileSyncHandler fundStandBenefitPlanFileSyncHandler;

    @Test
    public void testHandle() {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXFBANKV4.name());
        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank(BankEnum.ZYXFBANKV4.name());
        clearingSyncComponentBo.setFileType(SyncFileComponentType.STAND_BENEFIT_PLAN);
//        clearingSyncComponentBo.setBucket("lattebank-bankgateway-sit");
//        clearingSyncComponentBo.setPath("Reconciliation_ZYXFBANKV4/standardPlan/%s_trust.txt");
        clearingSyncComponentBo.setSyncDate("20230505");
        fundStandBenefitPlanFileSyncHandler.handle(clearingSyncComponentBo);
    }
}

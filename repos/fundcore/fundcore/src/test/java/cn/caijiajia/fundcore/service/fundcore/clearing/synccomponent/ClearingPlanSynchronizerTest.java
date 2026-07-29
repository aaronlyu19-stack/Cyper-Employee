package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class ClearingPlanSynchronizerTest extends BaseTest {

    @Autowired
    ClearingPlanSynchronizer service;

    @Test
    public void syncPlan() {

        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("ZRTRUST");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.SYNC_HB_PLAN);
        clearingSyncComponentBo.setBucket("lattebank-bankgateway-sit");
        clearingSyncComponentBo.setPath("Reconciliation_ZRTRUST/syncplan/%s_trust.txt");
        clearingSyncComponentBo.setSyncDate("20230213");
        DbKeyThreadlocalStore.setBankThreadLocal(clearingSyncComponentBo.getBank());
        service.syncPlan(clearingSyncComponentBo);
    }

    @Test
    public void syncPlan2() {

        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("ZRTRUST");
        clearingSyncComponentBo.setSyncDate("20230213");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.SYNC_HB_PLAN);
        DbKeyThreadlocalStore.setBankThreadLocal(clearingSyncComponentBo.getBank());
        service.syncPlan(clearingSyncComponentBo);
    }

    @Test
    public void testTestSyncPlan() {
        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("ZYXFBANKV4");
        clearingSyncComponentBo.setSyncDate("20230504");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.BENEFIT_PLAN);
        DbKeyThreadlocalStore.setBankThreadLocal(clearingSyncComponentBo.getBank());
        service.syncPlan(clearingSyncComponentBo);
    }
}

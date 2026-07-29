package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FundCoreRechargeFlowRestoreService  extends FundCoreFlowRestoreService {
    @Autowired
    private Configs configs;

    @Autowired
    private BfFlowService bfFlowService;

    public void processTaskByStatus(BizFlowStatus bizFlowStatus) {
        Integer count = bfFlowService.countBfFlowInfoExampleByTaskAndStatus(configs.getRechargeBizFlowJobBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal()), bizFlowStatus);
        if (count == 0) {
            return ;
        }
        Integer limit = 100 > count ? count : 100;
        List<BfFlowInfo> bfFlowInfos = bfFlowService.getBfFlowInfoExampleByTaskAndStatusByLimit(configs.getRechargeBizFlowJobBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal()), bizFlowStatus, limit);
        processTask(bfFlowInfos, DbKeyThreadlocalStore.getBankThreadLocal());
    }

    public void processSpecificTask() {
        processTaskByStatus(BizFlowStatus.INIT);
        processTaskByStatus(BizFlowStatus.PAUSED);
    }
}
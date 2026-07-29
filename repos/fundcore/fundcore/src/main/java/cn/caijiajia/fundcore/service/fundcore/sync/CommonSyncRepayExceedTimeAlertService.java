package cn.caijiajia.fundcore.service.fundcore.sync;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CommonSyncRepayExceedTimeAlertService {

    @Autowired
    private CommonService commonService;

    public boolean inSpecificDarkPeriod(String bizType) {
        return commonService.inSpecificDarkPeriod(DbKeyThreadlocalStore.getBankThreadLocal(), bizType);
    }

    public boolean existUnSyncRepayOrder() {
        return false;
    }

    public boolean existUnRebuyOrder() {
        return false;
    }
}

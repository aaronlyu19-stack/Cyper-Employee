package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonSyncRepayService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

@Slf4j
@JobInfo
public class CommonSyncRepayJob extends BatchHandleTaskExecutor {

    @Autowired
    private List<CommonSyncRepayService> commonSyncRepayServiceList;


    @Override
    protected void handleTaskByDate(Date date) {
        CommonSyncRepayService concreteSyncRepayService = ServiceSupportUtils.getAnalysisService(commonSyncRepayServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        concreteSyncRepayService.handleTaskByDate(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        CommonSyncRepayService concreteSyncRepayService = ServiceSupportUtils.getAnalysisService(commonSyncRepayServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        concreteSyncRepayService.handleTaskByOrderNo(str);
    }
}

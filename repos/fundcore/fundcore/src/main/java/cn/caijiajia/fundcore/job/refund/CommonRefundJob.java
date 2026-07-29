package cn.caijiajia.fundcore.job.refund;

import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonRefundService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

@JobInfo(jobName = "commonRefundJob")
public class CommonRefundJob extends BatchHandleTaskExecutor {

    @Autowired
    private List<CommonRefundService> commonRefundServiceList;


    @Override
    protected void handleTaskByDate(Date date) {

        CommonRefundService analysisService = ServiceSupportUtils.getAnalysisService(commonRefundServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        analysisService.handleTaskByDate(date);
    }

    @Override
    protected void handleTaskByOther(String str) {

        CommonRefundService analysisService = ServiceSupportUtils.getAnalysisService(commonRefundServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        analysisService.handleTaskByOrderNo(str);

    }
}

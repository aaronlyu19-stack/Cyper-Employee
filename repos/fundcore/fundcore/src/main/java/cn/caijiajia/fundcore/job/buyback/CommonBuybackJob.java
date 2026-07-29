package cn.caijiajia.fundcore.job.buyback;

import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonBuyBackService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;


@JobInfo
public class CommonBuybackJob extends BatchHandleTaskExecutor {

    @Autowired
    private List<CommonBuyBackService> commonBuyBackServiceList;


    @Override
    protected void handleTaskByDate(Date date) {
        CommonBuyBackService concreteBuyBackService = ServiceSupportUtils.getAnalysisService(commonBuyBackServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        concreteBuyBackService.handleTaskByDate(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        CommonBuyBackService concreteBuyBackService = ServiceSupportUtils.getAnalysisService(commonBuyBackServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        concreteBuyBackService.handleTaskByOrderNo(str);
    }
}

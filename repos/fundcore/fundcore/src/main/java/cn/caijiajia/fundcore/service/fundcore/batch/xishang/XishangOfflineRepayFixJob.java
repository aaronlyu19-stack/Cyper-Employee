package cn.caijiajia.fundcore.service.fundcore.batch.xishang;


import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@XishangJobActive
@JobInfo(jobName = "xishangOfflineRepayFixJob")
public class XishangOfflineRepayFixJob extends FundcoreJobExecutor {

    @Autowired
    private XishangOfflineRepayFixService fixService;

    @Override
    public void executeInternal(String externalData) {
        fixService.multiPush(externalData);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHANG.name());
        return externalData;
    }
}

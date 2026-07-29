package cn.caijiajia.fundcore.job.margin;


import cn.caijiajia.fundcore.config.job.SrcbankJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.SrcbankFixService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;


@JobInfo(jobName = "srcbankFixJob")
@SrcbankJobActive
public class SrcbankFixJob extends FundcoreJobExecutor {

    @Autowired
    private SrcbankFixService srcbankFixService;



    @Override
    protected void executeInternal(String externalData) {
        this.srcbankFixService.executeFix();
    }

    /**
     * 设置动态数据源
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
        return externalData;
    }
}

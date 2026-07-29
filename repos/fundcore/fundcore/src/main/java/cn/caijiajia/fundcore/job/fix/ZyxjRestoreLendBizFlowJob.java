package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.restoredata.ZyxjRestoreLendBizFlowService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@JobInfo(jobName = "zyxjRestoreLendBizFlowJob")
public class ZyxjRestoreLendBizFlowJob extends FundcoreJobExecutor {

    @Autowired
    private ZyxjRestoreLendBizFlowService zyxjRestoreLendBizFlowService;
    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXJ.name());
        List<String> bizSerials = configs.getRestoreBizSerials();
        for (String bizSerial : bizSerials) {
            zyxjRestoreLendBizFlowService.createBizFlow(bizSerial,BankEnum.ZYXJ.name());
        }
    }
}

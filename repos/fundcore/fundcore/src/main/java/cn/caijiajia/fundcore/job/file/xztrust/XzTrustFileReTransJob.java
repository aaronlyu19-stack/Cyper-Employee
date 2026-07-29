package cn.caijiajia.fundcore.job.file.xztrust;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.XzTrustFileReService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 西藏信托-文件重传
 */
@Slf4j
@JobInfo(jobName = "xzTrustFileReTransJob")
public class XzTrustFileReTransJob extends FundcoreJobExecutor {
    @Autowired
    private XzTrustFileReService xzTrustFileReService;
    @Override
    protected void executeInternal(String externalData) {
        xzTrustFileReService.reFileUpLoad();
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XZTRUST.name());
        return externalData;
    }
}

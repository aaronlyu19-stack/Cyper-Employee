package cn.caijiajia.fundcore.job.file.xwyh;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xwyh.XwyhUploadStagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 用于贷后上传前一天所有借款成功的还呗的还款计划给新网
 */
@Slf4j
@JobInfo(jobName = "xwyhUploadStagePlanJob")
public class XwyhUploadStagePlanJob extends FundcoreJobExecutor {
    @Autowired
    private XwyhUploadStagePlanService xwyhUploadStagePlanService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> xwyhUploadStagePlanService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XWYH.toString());
        return externalData;
    }
}

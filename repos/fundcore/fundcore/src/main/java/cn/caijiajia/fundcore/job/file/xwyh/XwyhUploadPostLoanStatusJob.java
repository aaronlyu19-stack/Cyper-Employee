package cn.caijiajia.fundcore.job.file.xwyh;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xwyh.XwyhUploadPostLoanStatusService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 用于上传前一天贷后订单分期的状态，包括借款，还款，逾期等贷后信息
 */
@Slf4j
@JobInfo(jobName = "xwyhUploadPostLoanStatusJob")
public class XwyhUploadPostLoanStatusJob extends FundcoreJobExecutor {
    @Autowired
    private XwyhUploadPostLoanStatusService xwyhUploadPostLoanStatusService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> xwyhUploadPostLoanStatusService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XWYH.toString());
        return externalData;
    }
}

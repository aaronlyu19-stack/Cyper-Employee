package cn.caijiajia.fundcore.job.reconciliation.psbcxj;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.impl.psbcxj.PsbcxjBatchDeductService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ReconciliationConstant.TYPE_DEDUCT;

@JobInfo(jobName = "psbcxjBatchDeductJob")
public class PsbcxjBatchDeductJob extends FundcoreJobExecutor {
    @Autowired
    private PsbcxjBatchDeductService psbcxjBatchDeductService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = StringUtils.isNotBlank(externalData) ? DateUtils.handleExternalData(externalData) : DateTime.now().withTimeAtStartOfDay().toDate();
        Optional.ofNullable(parseDate).ifPresent(date -> psbcxjBatchDeductService.execute(date, TYPE_DEDUCT));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PSBCXJ.name());
        return externalData;
    }
}

package cn.caijiajia.fundcore.job.reconciliation.fmbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.LendReconService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.fmbank.FmBankLendReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "fmbankLendReconJob")
public class FmbankLendReconJob extends LendReconJob {


    @Autowired
    private FmBankLendReconService fmBankLendReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        fmBankLendReconService.begin(date, ReconciliationConstant.TYPE_LEND);
    }
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMBANK.name());
        return externalData;
    }
}

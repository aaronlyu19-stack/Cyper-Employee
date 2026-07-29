package cn.caijiajia.fundcore.job.reconciliation.njbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * Created by huangshimin on 2022-08-02.
 */
@JobInfo
public class NyfbcfcBuyBackReconJob extends FundcoreJobExecutor {

    @Autowired
    private BatchJobSynService batchJobSynService;

    @Override
    protected void executeInternal(String externalData) {
        Boolean uncheck = false;
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        if (StringUtils.isNotBlank(externalData)) {
            //如果设置了参数
            if (Boolean.valueOf(externalData)) {
                uncheck = true;
            } else {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            }
        }
        batchJobSynService.executeJobUncheck(ReconciliationConstant.TYPE_REPAY, date, uncheck);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NYFBCFC.toString());
        return externalData;
    }
}


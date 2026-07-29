package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundStandardOfflineRepayService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * Created by huangshimin on 2022-02-21.
 */
@JobInfo
public class DxalBankOfflineRepayRePushJob extends FundcoreJobExecutor {

    @Autowired
    private FundStandardOfflineRepayService fundStandardOfflineRepayService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate;
        if (StringUtils.isNotBlank(externalData)) {
            parseDate = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            parseDate = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        Optional.ofNullable(parseDate).ifPresent(date -> fundStandardOfflineRepayService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DXALBANK.toString());
        return externalData;
    }
}

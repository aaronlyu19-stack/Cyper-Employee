package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.TcqzcRepayPlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * Created by huangshimin on 2021-11-03.
 */
@JobInfo
public class CiticcfcFixSfyxS3FileDataJob extends FundcoreJobExecutor {

    @Autowired
    private CiticcfcFixByS3FileDataService citiccfcFixByS3FileDataService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).toDate();
        }
        String bankl=DbKeyThreadlocalStore.getBankThreadLocal();
        citiccfcFixByS3FileDataService.uploadFile(bankl,date,"CREDIT","CiticcfcFixSfzzFileData.csv");
    }
}

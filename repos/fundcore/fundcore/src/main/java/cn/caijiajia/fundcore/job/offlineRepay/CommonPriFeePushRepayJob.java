package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.batch.FundStandardPriFeeRepayService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 本息结清hold账推送资方
 *
 * Created by huangshimin on 2022-12-07.
 */
@JobInfo
public class CommonPriFeePushRepayJob extends FundcoreJobExecutor {

    @Autowired
    private FundStandardPriFeeRepayService fundStandardPriFeeRepayService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> fundStandardPriFeeRepayService.execute(date));
    }
}

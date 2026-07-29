package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.FixClearingDataService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author liuchenglong
 * @date 2022/08/29/15:12
 */
@JobInfo(jobName = "repayClearingFixJob")
public class RepayClearingFixJob extends FundcoreJobExecutor {

    @Autowired
    private FixClearingDataService fixClearingDataService;

    @Override
    public void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        // 代偿还款
        fixClearingDataService.execute(date);
    }
}

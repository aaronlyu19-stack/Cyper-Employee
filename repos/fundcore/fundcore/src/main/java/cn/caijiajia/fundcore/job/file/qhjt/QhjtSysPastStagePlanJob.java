package cn.caijiajia.fundcore.job.file.qhjt;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.qhjt.QhjtSyncStagePlanService;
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
@JobInfo(jobName = "qhjtSysPastStagePlanJob")
public class QhjtSysPastStagePlanJob extends FundcoreJobExecutor {
    @Autowired
    private QhjtSyncStagePlanService qhjtSyncStagePlanService;

    @Override
    protected void executeInternal(String externalData) {
        if (externalData.contains("#")) {
            String[] dateList = externalData.split("#");
            Date start = DateUtils.stringToDate(dateList[0], "yyyyMMdd");
            Date end = DateUtils.stringToDate(dateList[1], "yyyyMMdd");
            qhjtSyncStagePlanService.execute(start, end);
            return;
        } else {
            Date date;
            if (StringUtils.isNotBlank(externalData)) {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            } else {
                date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
            }
            qhjtSyncStagePlanService.execute(date);
        }
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QHJT.name());
        return externalData;
    }
}

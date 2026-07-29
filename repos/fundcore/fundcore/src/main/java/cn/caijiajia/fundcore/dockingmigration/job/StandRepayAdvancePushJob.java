package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.fundcore.dockingmigration.service.StandRepayAdvanceService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Splitter;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 外部参数格式为：bank#now/yyyyMMdd
 *
 * @author huangshimin
 * @date 2023/12/8
 */
@JobInfo
public class StandRepayAdvancePushJob extends JobExecutor {

    @Autowired
    private StandRepayAdvanceService standRepayAdvanceService;

    @Override
    public JobResult execute(String externalData) {
        try {
            List<String> stringList = Splitter.on("#").splitToList(externalData);
            DbKeyThreadlocalStore.setBankThreadLocal(stringList.get(0));
            List<Date> dateList = DateUtils.covertHandleDateList(stringList.get(1));
            dateList.forEach(standRepayAdvanceService::executeRepayAdvance);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}

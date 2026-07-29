package cn.caijiajia.fundcore.job.base;

import cn.caijiajia.fundcore.job.filter.JobTempCancelInterceptor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobManager;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 对动态数据源的支持，重写JobExecutor方法
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 10:18
 * @Version 1.0
 **/
@Slf4j
public abstract class FundcoreJobExecutor extends JobExecutor {

    @Autowired
    protected JobTempCancelInterceptor jobTempCancelInterceptor;

    @Override
    public JobResult execute(String jobScheduleId,String externalData) {
        try {
            //检查点如果RunningFlag 为false,则退出
            if(!JobManager.getRunningFlag(jobScheduleId)){
                log.warn("系统即将部署，任务暂停执行,{}", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS.getValue()));
                return new JobResult(JobCodeMessages.CANCEL_CODE , JobCodeMessages.CANCEL_MESSAGE);
            }

            externalData = analysisDbKey(externalData);
            executeInternal(externalData);
            //增加对账后对账结果的生成
            createRecon(externalData);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * @param externalData
     */
    protected abstract void executeInternal(String externalData);

    /**
     * 设置资方
     *
     * @param externalData
     */
    protected String analysisDbKey(String externalData) {
        int idx = externalData.indexOf(",");
        if (idx >= 0) {
            DbKeyThreadlocalStore.setBankThreadLocal(externalData.substring(0, idx));
            externalData = externalData.substring(idx + 1);
        } else {
            DbKeyThreadlocalStore.setBankThreadLocal(externalData);
        }
        return externalData;
    }

    //创建对账结果process并上传到资方
    protected void createRecon(String externalData) {
    }
}

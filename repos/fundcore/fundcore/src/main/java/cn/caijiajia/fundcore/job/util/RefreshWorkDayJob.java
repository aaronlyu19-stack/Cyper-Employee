package cn.caijiajia.fundcore.job.util;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.WorkDayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * 刷新工作日
 * 读取oss外表文件，将工作日写入到confplus
 */
@Slf4j
@JobInfo(jobName = "refreshWorkDayJob")
public class RefreshWorkDayJob extends JobExecutor {

    @Autowired
    private WorkDayService workDayService;


    @Override
    public JobResult execute(String externalData) {
        Map externalMap = JSON.parseObject(externalData, Map.class);
        String bucket = externalMap.get("bucket").toString();
        String ossPath = externalMap.get("ossPath").toString();
        workDayService.saveWorkDayToConfPlus(bucket, ossPath);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

package cn.sunline.batch.exectorJob.datarecovery;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.datarecovery.RecoverClsOrderService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/**
 * @program: cls-parent
 * @description: 还款冲销恢复cls_order数据
 * @author: moruihai
 * @create: 2024-01-17 10:37
 **/

@JobInfo(jobName = "recoverClsOrderJob")
public class RecoverClsOrderJob extends JobExecutor {
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private RecoverClsOrderService recoverClsOrderService;

    @Override
    public JobResult execute(String externalData) {
        if(StringUtils.isBlank(externalData)){
            log.error("输入数据为空");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        recoverClsOrderService.recoveryProcess(Arrays.asList(StringUtils.split(externalData, ",")));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

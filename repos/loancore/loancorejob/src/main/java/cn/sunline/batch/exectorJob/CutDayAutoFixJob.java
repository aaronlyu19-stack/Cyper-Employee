package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.own.batch.logmonitor.CutDayAutoFixService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.exception.ProcessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Arrays;

/**
 * @program: cls-parent
 * @description:日切失败自动执行
 * @author: moruihai
 * @create: 2023-03-20 16:15
 **/

@JobInfo(jobName = "cutDayAutoFixJob")
public class CutDayAutoFixJob extends JobExecutor {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RKbBatchInst rkbBatchInst;

    @Autowired
    private OperationService operatorService;

    @Autowired
    private CutDayAutoFixService cutDayAutoFixService;

    private static final String CLS_DAILY_INST_ID = "1";

    @Override
    public JobResult execute(String externalData) {
        try {
            KbBatchInst inst = queryKbBatchInst();
            if (!JobStatusDef.FAILED.equals(inst.getJobStatus())) {
                logger.info("启动批量实例id{}当前状态不为失败",Long.valueOf(CLS_DAILY_INST_ID));
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            //修复执行表中状态不为失败的节点
            cutDayAutoFixService.updateData(inst.getJobExecutionId());
            //再次查询数据是否已经执行完毕
            if(!cutDayAutoFixService.judgeJobExecutionStatusFinal(inst.getJobExecutionId())){
                logger.info("启动批量实例id{}存在非终态数据",Long.valueOf(CLS_DAILY_INST_ID));
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            //再次判断inst状态
            KbBatchInst instAgain = queryKbBatchInst();
            if (!JobStatusDef.FAILED.equals(instAgain.getJobStatus())) {
                logger.info("启动批量实例id{}当前状态不为失败",Long.valueOf(CLS_DAILY_INST_ID));
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            //触发重试
            triggerJobRun();
        } catch (Exception e) {
            logger.error("重试日切异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void triggerJobRun(){
        //调job执行
        KC.threadLocal.setUserId(Constants.USER_ID);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        operatorService.startBatch(Arrays.asList(CLS_DAILY_INST_ID));
    }

    private KbBatchInst queryKbBatchInst(){
        return rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID))
                .orElseThrow(new ProcessException("批量实例不存在"));


    }


}

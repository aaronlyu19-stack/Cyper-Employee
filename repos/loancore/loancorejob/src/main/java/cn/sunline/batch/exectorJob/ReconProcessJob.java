package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.cls.infrastructure.shared.model.ClsFileInfo;
import cn.sunline.cls.own.batch.dataRecon.zyxf.s1000.ZYXFCheckFilegwSuccess;
import cn.sunline.cls.param.enums.FileReconEnum;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/04/08 18:40
 */

@JobInfo(jobName = "reconProcessJob")
public class ReconProcessJob extends JobExecutor {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private ZYXFCheckFilegwSuccess checkFilegwSuccess;

    @Autowired
    private OperationService operatorService;

    @Override
    public JobResult execute(String externalData) {
        try {
            logger.info("启动批量实例id为:{}",externalData);
            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            FileReconEnum fileReconEnum = FileReconEnum.getEnumByBizName(externalData);
            if(fileReconEnum== null){
                logger.error("reconProcessJob外部参数异常,{}", externalData);
            }

            ClsFileInfo clsFileInfo = checkFilegwSuccess.queryFileInfo(fileReconEnum);
            if(checkFilegwSuccess.needProcessFile(clsFileInfo)){
                if(FileReconEnum.ZYXFBANK.equals(fileReconEnum)){
                    checkFilegwSuccess.save(clsFileInfo);
                }
                //checkFilegwSuccess.save(clsFileInfo);
                operatorService.startBatch(Arrays.asList(externalData));
            }
        }catch (Exception e){
            logger.error("发送ReconProcessJob消息异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}

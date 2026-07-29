package cn.caijiajia.accountingoperation.job.abs;

import cn.caijiajia.accountingoperation.constant.ABS.ABSFileTypeEnum;
import cn.caijiajia.accountingoperation.service.abs.IDataProcessService;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/02/06 23:46
 */
@Slf4j
@JobInfo(jobName = "absSchedulePlanJob")
public class ABSSchedulePlanJob extends ABSProcessDataJob{
    @Autowired
    private IDataProcessService dataProcessService;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public void handleAbsData(String dealDate, Integer limit){
        //还款计划
        String key = "ao:absSchedulePlanJob:" + ABSFileTypeEnum.PAYSCHEDULEINFO.getType();
        try {
            distributedLock.lock(key);
            log.info("######还款计划:" + ABSFileTypeEnum.PAYSCHEDULEINFO.getType());
            dataProcessService.dealABSFileInfo(dealDate, ABSFileTypeEnum.PAYSCHEDULEINFO.getType(), limit, ABSFileTypeEnum.PAYSCHEDULEINFO.getDataName(), ABSFileTypeEnum.PAYSCHEDULEINFO.getOkName());
        } catch (Exception e) {
            log.error("处理absSchedulePlanJob:" + ABSFileTypeEnum.PAYSCHEDULEINFO.getType(), e);
        } finally {
            distributedLock.unlock(key);
        }
    }
}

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
 * @create: 2020/02/06 23:47
 */
@Slf4j
@JobInfo(jobName = "absPayInfoJob")
public class ABSPayInfoJob  extends ABSProcessDataJob{

    @Autowired
    private IDataProcessService dataProcessService;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public void handleAbsData(String dealDate, Integer limit){
        //实还流水
        String key = "ao:absPayInfoJob:" + ABSFileTypeEnum.PAYBACKINFO.getType();
        try {
            distributedLock.lock(key);
            log.info("######实还流水:" + ABSFileTypeEnum.PAYBACKINFO.getType());
            dataProcessService.dealABSFileInfo(dealDate, ABSFileTypeEnum.PAYBACKINFO.getType(), limit, ABSFileTypeEnum.PAYBACKINFO.getDataName(), ABSFileTypeEnum.PAYBACKINFO.getOkName());
        } catch (Exception e) {
            log.error("处理ABSPayInfoJob:" + ABSFileTypeEnum.PAYBACKINFO.getType(), e);
        } finally {
            distributedLock.unlock(key);
        }
    }
}

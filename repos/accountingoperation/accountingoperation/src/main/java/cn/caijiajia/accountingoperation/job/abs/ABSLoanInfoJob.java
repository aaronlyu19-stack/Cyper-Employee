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
 * @create: 2020/02/06 23:45
 */
@Slf4j
@JobInfo(jobName = "absLoanInfoJob")
public class ABSLoanInfoJob extends ABSProcessDataJob {
    @Autowired
    private IDataProcessService dataProcessService;
    @Autowired
    public DistributedLock distributedLock;

    @Override
    public void handleAbsData(String dealDate, Integer limit){
        //1.贷款信息
        String key = "ao:absLoanInfoJob:" + ABSFileTypeEnum.APPLYINFO.getType();
        try {
            distributedLock.lock(key);
            log.info("######贷款信息:" + ABSFileTypeEnum.APPLYINFO.getType());
            dataProcessService.dealABSFileInfo(dealDate, ABSFileTypeEnum.APPLYINFO.getType(), limit, ABSFileTypeEnum.APPLYINFO.getDataName(), ABSFileTypeEnum.APPLYINFO.getOkName());
        } catch (Exception e) {
            log.error("处理贷款信息:" + ABSFileTypeEnum.APPLYINFO.getType(), e);
        } finally {
            distributedLock.unlock(key);
        }

    }

}

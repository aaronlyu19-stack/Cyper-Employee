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
@JobInfo(jobName = "absBuyBackDataJob")
public class ABSBuyBackDataJob extends ABSProcessDataJob{

    @Autowired
    private IDataProcessService dataProcessService;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public void handleAbsData(String dealDate, Integer limit){

        String key = "ao:absBuyBackDataJob:" + ABSFileTypeEnum.BUYBACKINFO.getType();
        try {
            distributedLock.lock(key);
            log.info("######回购信息:" + ABSFileTypeEnum.BUYBACKINFO.getType());
            //回购信息
            dataProcessService.dealABSFileInfo(dealDate, ABSFileTypeEnum.BUYBACKINFO.getType(), limit, ABSFileTypeEnum.BUYBACKINFO.getDataName(), ABSFileTypeEnum.BUYBACKINFO.getOkName());

        } catch (Exception e) {
            log.error("处理data入库发生错误:lastId:" + ABSFileTypeEnum.BUYBACKINFO.getType(), e);
        } finally {
            distributedLock.unlock(key);
        }
    }
}

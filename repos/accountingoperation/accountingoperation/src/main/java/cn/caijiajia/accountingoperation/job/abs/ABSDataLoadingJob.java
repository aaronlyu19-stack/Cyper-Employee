package cn.caijiajia.accountingoperation.job.abs;

import cn.caijiajia.accountingoperation.bo.abs.ABSProcessDataBo;
import cn.caijiajia.accountingoperation.bo.abs.LoadDataBo;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.abs.IDataLoadingService;
import cn.caijiajia.accountingoperation.service.abs.IDataProcessService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/27 14:12
 */
@Slf4j
@JobInfo(jobName = "absDataLoadingJob")
public class ABSDataLoadingJob extends JobExecutor {
    @Autowired
    private IDataLoadingService dataLoadingService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private IDataProcessService dataProcessService;

    @Override
    public JobResult execute(String s) {
        try {
            handleDatas(AccountingOperationUtil.getLimit(s));
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw ExceptionUtils.innerError("发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleDatas(int limit){
        Long lastId = dataLoadingService.selectTodayLastId(Constants.ABS_DATA_LOAN);
        lastId = (lastId== null ? Long.valueOf(0) : lastId);
        //拉取数据
        LoadDataBo loadDataBo = dataLoadingService.dataLoading(lastId,limit);
        while(loadDataBo != null){
            List<ABSProcessDataBo> absProcessDataBoList = loadDataBo.getAbsProcessDataBoList();
            lastId = loadDataBo.getLastId();
            handleProcessData(absProcessDataBoList, lastId);
            loadDataBo = dataLoadingService.dataLoading(lastId,limit);
        }
    }



    private void handleProcessData(List<ABSProcessDataBo> batchProcessDataBos, Long lastId) {
        String key = "ao:absDataLoadingJob:" + lastId;
        try {
            distributedLock.lock(key);
            log.info("######处理data入库:" + lastId);
            dataProcessService.batchInsert(batchProcessDataBos, lastId);
        } catch (Exception e) {
            log.error("处理data入库发生错误:lastId:" + lastId, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

}

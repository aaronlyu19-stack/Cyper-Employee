package cn.caijiajia.accountingoperation.job.manualdeduct;

import cn.caijiajia.accountingoperation.bo.JobCommonBo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskRequest;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.job.repayreverse.BaseJob;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: ares批量接口处理
 * @Date:Create: in 2024/4/16 15:21
 */

@Slf4j
@JobInfo(jobName = "manualDeductBatchRequestJob")
public class ManualDeductBatchRequestJob extends BaseJob<ManualDeductTaskRequest> {

    @Autowired
    private ManualDeductTaskRepository manualDeductTaskRepository;


    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    /**
     * 查询需要处理的数据
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @return
     */
    @Override
    public List<ManualDeductTaskRequest> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit)
                .requestType(ManualDeductRequestTypeEnum.BATCH_MANUAL_DEDUCT)
                .handleStatus(ManualDeductTaskStatus.INIT.name()).build();
        return manualDeductTaskRepository.queryHandleDatas(jobCommonBo);
    }

    @Override
    protected String distributedLockKey(ManualDeductTaskRequest bo) {
        return "AO:OR:manualDeductBatchRequestJob:" + bo.getRequestSerial();
    }

    /**
     * 处理
     * @param bo
     */
    @Override
    public void process(ManualDeductTaskRequest bo) {
        log.info("处理批量扣款job, requestSerial = {}, batchNo{}", bo.getRequestSerial(), bo.getBatchNo());
        manualDeductCommonService.handleManualDeductTaskRequest(bo);
    }
}

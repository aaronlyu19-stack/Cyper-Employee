package cn.caijiajia.accountingoperation.job.tag;

import cn.caijiajia.accountingoperation.bo.JobCommonBo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductRequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.common.constants.tag.TagApplyStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagRequestTypeEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductTaskRequest;
import cn.caijiajia.accountingoperation.job.repayreverse.BaseJob;
import cn.caijiajia.accountingoperation.repository.ManualDeductTaskRepository;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * ares批量接口处理
 */
@Slf4j
@JobInfo(jobName = "tagDataRecordBatchRequestJob")
public class TagDataRecordBatchRequestJob extends BaseJob<String> {

    @Autowired
    private MarkTagService markTagService;


    /**
     * 查询需要处理的数据
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit          条数
     * @return 要处理的批次号
     */
    @Override
    public List<String> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        JobCommonBo jobCommonBo = JobCommonBo.builder()
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .limtCnt(limit)
                .tagRequestType(TagRequestTypeEnum.INTERFACE_ASYNC.getValue())
                .handleStatus(TagApplyStatusEnum.INIT.name()).build();
        return markTagService.queryHandleDatas(jobCommonBo);
    }

    @Override
    protected String distributedLockKey(String batchNo) {
        return "AO:OR:TagDataRecordBatchRequestJob:" + batchNo;
    }

    /**
     * 处理
     * @param batchNo 批次号
     */
    @Override
    public void process(String batchNo) {
        log.info("处理批量扣款job, batchNo{}",batchNo);
        markTagService.handleTagDataRecordBatchRequest(batchNo);
    }
}

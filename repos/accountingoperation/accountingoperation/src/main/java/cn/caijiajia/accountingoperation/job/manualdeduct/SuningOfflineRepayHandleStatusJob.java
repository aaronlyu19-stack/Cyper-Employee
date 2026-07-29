package cn.caijiajia.accountingoperation.job.manualdeduct;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.job.repayreverse.BaseJob;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 处理人工扣款的状态-补偿job
 * @author: xiajiyun
 * @createDate: 2021-08-10 2:20 下午
 */
@Slf4j
@JobInfo(jobName = "suningOfflineRepayHandleStatusJob")
public class SuningOfflineRepayHandleStatusJob extends BaseJob<ManualDeductDataRecord> {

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
    public List<ManualDeductDataRecord> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        return manualDeductCommonService.selectHandleStatusBySuning(ManualDeductResultEnum.getNotFinalStatus(), limit);
    }

    @Override
    protected String distributedLockKey(ManualDeductDataRecord bo) {
        return "AO:SNANK:suningOfflineRepayHandleStatusJob:" + bo.getDeductExecNo();
    }

    /**
     * 处理
     * @param bo
     */
    @Override
    public void process(ManualDeductDataRecord bo) {
        log.info("处理苏宁线下还款的状态-补偿job, deductExecNo = {}", bo.getDeductExecNo());
        // 查询甜橙金融结果
        if(Constants.TCJR.equals(bo.getDeductChanel())){
            List<ManualDeductionFlow> manualDeductionFlows = manualDeductCommonService.queryManualDeductionFlow(bo);
            if(CollectionUtils.isNotEmpty(manualDeductionFlows)){
                manualDeductionFlows.forEach(manualDeductionFlow -> {
                    manualDeductCommonService.queryWithHoldResult(bo, manualDeductionFlow);
                });
            }
        }else{
            // 查询RE结果
            manualDeductCommonService.processSelectHandleStatus(bo);
        }
    }
}

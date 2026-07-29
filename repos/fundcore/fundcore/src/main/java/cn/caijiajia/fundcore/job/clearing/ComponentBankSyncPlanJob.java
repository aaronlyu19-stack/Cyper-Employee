package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanChangeContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayPlanChangeHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

/**
 * 分润资方同步资方计划
 *
 * @Author chenzhe
 * @Date 2022-05-05 14:14
 * @Version 1.0
 **/

@Slf4j
@JobInfo(jobName = "componentBankSyncPlanJob")
public class ComponentBankSyncPlanJob extends JobExecutor {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayPlanChangeHandler clearingRepayPlanChangeHandler;

    @Override
    public JobResult execute(String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(externalData);
            List<StagePlan> stagePlans = stagePlanService.getOverDueStagePlans();
            log.info("获取到需要更新分期总数为：{}", stagePlans.size());
            for (StagePlan stagePlan : stagePlans) {
                try {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
                    if (stageOrder == null) {
                        log.info("获取不到对应的订单,{}",stagePlan.getStageOrderNo());
                        continue;
                    }

                    RepayPlanItemBo repayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stagePlan.getStageNo());
                    if (repayPlan != null && StringUtils.isNotBlank(repayPlan.getLastPenaltyDate())) {
                        if (LocalDate.now().compareTo(LocalDateUtils.stringToLocalDate(repayPlan.getLastPenaltyDate(), DateStyle.YYYY_MM_DD.getValue())) <= 0) {
                            log.info("该分期今日已更新:{},{}", repayPlan.getStageOrderNo(),repayPlan.getStageNo());
                            continue;
                        }
                    }

                    clearingRepayPlanChangeHandler.handle(ClearingRepayPlanChangeContext.builder()
                            .bank(stageOrder.getFund())
                            .assetId(stageOrder.getAssetId())
                            .uid(stageOrder.getUid())
                            .orderNo(stageOrder.getStageOrderNo())
                            .build());
                } catch (Exception e) {
                    log.warn("componentBankSyncPlanJob，分润资方还款数据同步异常,stagePlan={}", JSON.toJSONString(stagePlan), e);
                }
            }
        } catch (Exception e) {
            log.warn("分润资方还款数据同步异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
//
//    public void syncLoanStage(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrder) {
//        Map<String, String> syncRepayInfoBsKey = repayConfigs.getSyncPlanBsKey();
//        String bsKey = syncRepayInfoBsKey.get(stageOrder.getFund());
//        if (StringUtils.isNotBlank(bsKey)) {
//            SyncLoanStageBo syncLoanStageBo = buildSyncLoanStageBo(repayPlanStoreResult, stageOrder);
//            bizFlowFactory.createBizFlow(bsKey, syncLoanStageBo.getBizSerial(), Maps.newHashMap(), syncLoanStageBo);
//
//        }
//    }

//    public SyncLoanStageBo buildSyncLoanStageBo(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrder) {
//        return SyncLoanStageBo.builder()
//                .uid(stageOrder.getUid())
//                .bank(stageOrder.getFund())
//                .bizSerial(UUID.randomUUID().toString())
//                .uid(stageOrder.getUid())
//                .bizSupport(BizSupportEnum.SYNC_LOAN)
//                .repayPlanStoreResult(repayPlanStoreResult)
//                .stageOrderNo(stageOrder.getStageOrderNo())
//                .build();
//    }

}

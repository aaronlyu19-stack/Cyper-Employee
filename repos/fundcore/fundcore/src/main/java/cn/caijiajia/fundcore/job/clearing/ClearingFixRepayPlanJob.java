package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.fundcore.bo.clearing.ClearingFixJobBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanChangeContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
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
import com.alibaba.fastjson.JSONObject;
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
@JobInfo(jobName = "clearingFixRepayPlanJob")
public class ClearingFixRepayPlanJob extends JobExecutor {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingRepayPlanChangeHandler clearingRepayPlanChangeHandler;

    @Override
    public JobResult execute(String externalData) {
        try {
            ClearingFixJobBo clearingFixJobBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), ClearingFixJobBo.class);
            DbKeyThreadlocalStore.setBankThreadLocal(clearingFixJobBo.getBank());
            List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlanByBo(clearingFixJobBo);
            log.info("获取到需要更新分期总数为：{}", repayPlanItemBoList.size());
            for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBoList) {
                try {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayPlanItemBo.getStageOrderNo());
                    if (stageOrder == null) {
                        log.info("获取不到对应的订单,{}", repayPlanItemBo.getStageOrderNo());
                        continue;
                    }

                    clearingRepayPlanChangeHandler.handle(ClearingRepayPlanChangeContext.builder()
                            .bank(stageOrder.getFund())
                            .assetId(stageOrder.getAssetId())
                            .uid(stageOrder.getUid())
                            .orderNo(stageOrder.getStageOrderNo())
                            .build());
                } catch (Exception e) {
                    log.warn("componentBankSyncPlanJob，分润资方还款数据同步异常,stagePlan={}", JSON.toJSONString(repayPlanItemBo), e);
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


}

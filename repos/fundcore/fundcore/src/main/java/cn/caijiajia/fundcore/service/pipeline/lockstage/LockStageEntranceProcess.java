package cn.caijiajia.fundcore.service.pipeline.lockstage;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.syncplan.CommLightFundRepayPlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class LockStageEntranceProcess extends AutoNameProcess<SyncLoanStageBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    protected ClearingCommonService clearingCommonService;

    @Autowired
    private CommLightFundRepayPlanService commLightFundRepayPlanService;

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private Configs configs;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    @Override
    /**
     * 执行同步分期计划的处理
     * 该方法尝试获取分布式锁以确保同一时间只有一个进程处理相同的分期订单号
     * 如果获取锁成功，则进行还款计划的同步；如果获取锁失败，则暂停处理
     *
     * @param processContext 进程上下文，包含处理过程中需要的上下文信息
     * @param syncLoanStageBo 同步分期计划的业务对象，包含需要同步的分期订单号等信息
     * @return ProcessResult 处理结果，包含处理状态和可能的错误信息
     */
    protected ProcessResult doProcess(ProcessContext<SyncLoanStageBo> processContext, SyncLoanStageBo syncLoanStageBo) {
        // 根据分期订单号生成同步锁的键
        String syncKey = String.format(PLAN_SYNC_PREFIX, syncLoanStageBo.getStageOrderNo());
        boolean isLocked = false;
        try {
            // 尝试获取分布式锁
            isLocked = distributedLock.tryLock(syncKey);
            if (!isLocked) {
                // 如果获取锁失败，暂停处理并返回
                return pause("获取锁失败，等待下次同步");
            }
            // 获取资方的还款计划 同步分期计划成分
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(syncLoanStageBo.getStageOrderNo());
            List<RepayPlanItemBo> repayPlanItemBos = commLightFundRepayPlanService.updatePlanBySyncPlan(stageOrder.getFund(), stageOrder.getStageOrderNo());
            if (CollectionUtils.isNotEmpty(repayPlanItemBos)) {
                // 获取本次变更的分期计划
                List<Integer> stageNoList = repayPlanItemBos.stream().map(RepayPlanItemBo::getStageNo).collect(Collectors.toList());
                List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrder.getStageOrderNo(), stageNoList);
                syncLoanStageBo.setAffectPlans(stagePlans);
                // 标记需要同步分期计划
                processContext.addFact(DecisionInputConstant.FACT_NEED_SYNC_LOAN_STAGE, StatusEnum.SUCCESS);
            }
        } catch (Exception e) {
            // 如果发生异常，则记录日志并根据缓存设置结果
            log.warn("LockStageEntranceProcess,同步分期计划异常:{}", JSONObject.toJSONString(syncLoanStageBo), e);
            return setCache(syncLoanStageBo) ? next() : pause();
        } finally {
            // 最后确保释放锁
            if (isLocked) {
                distributedLock.unlock(syncKey);
            }
        }
        // 如果处理成功，继续下一个流程
        return next();
    }



    /**
     *
     * 此方法主要用于处理缓存时间的设置和检查，以确保信息的同步操作不会过期
     *
     * @param syncLoanStageBo 同步分期对象，用于缓存处理
     * @return 返回一个布尔值，表示是否成功设置了缓存信息
     */
    private boolean setCache(SyncLoanStageBo syncLoanStageBo) {
        // 参数校验
        if (syncLoanStageBo == null) {
            log.warn("LockStageEntranceProcess,setCache()参数为空");
            return false;
        }

        try {
            Long cacheTime = syncLoanStageBo.getCacheTime();
            if (cacheTime != null) {
                // 使用 Instant 和 Duration 避免手动计算时间
                Instant now = Instant.now();
                Instant overTime = Instant.ofEpochMilli(cacheTime).plus(Duration.ofDays(configs.getSyncStageFailDay()));
                if (now.isAfter(overTime)) {
                    // 如果当前时间在缓存过期时间之后，则记录日志并结束流程
                    log.warn("LockStageEntranceProcess,同步分期计划异常超时，流程结束:{}", JSONObject.toJSONString(syncLoanStageBo));
                    return true;
                }
            } else {
                // 如果没有设置缓存时间，则设置当前时间为缓存时间
                syncLoanStageBo.setCacheTime(System.currentTimeMillis());
            }
        } catch (Exception e) {
            // 处理未知异常
            log.warn("LockStageEntranceProcess,setCache()发生未知异常,{}", JSONObject.toJSONString(syncLoanStageBo), e);
        }
        // 默认返回值，表示缓存设置成功
        return false;
    }



}

package cn.caijiajia.fundcore.service.fundcore.order;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ThreadPoolTaskExecutorConfig;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.LightAssetsLimitService;
import cn.caijiajia.fundcore.service.fundcore.repay.syncplan.CommLightFundRepayPlanService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;

@Slf4j
@Service
public class SyncLoanStageService {
    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private CommLightFundRepayPlanService commLightFundRepayPlanService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private LightAssetsLimitService lightAssetsLimitService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Resource(name = ThreadPoolTaskExecutorConfig.SYNC_LOAN_LOCK_STAGE_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    private static final String SYNC_LOAN_LOCK_STAGE_GRAY_CHECKER_BUSINESS_TYPE = "syncLoanLockStage";

    private static final String SYNC_LOAN_LOCK_STAGE_GRAY_CHECKER_CONFIG_KEY = "switchToThreadPool";

    /**
     * 从资方接口同步还款计划
     * @param stageOrder 订单表数据
     * @param enableFallback 灰度内如果线程池执行任务失败是否拉起业务流做兜底
     */
    public void syncLoanStage(StageOrder stageOrder, boolean enableFallback) {
        String uid = stageOrder.getUid();
        if (!enableSwitchToThreadPool(uid)) {
            // 灰度外拉起业务流
            this.createSyncLoanLockStageBizFlow(stageOrder);
            return;
        }
        // 灰度内，判断是轻资产就提交任务。全切后可以去掉配置 fundcore_sync_loan_stage_bsKey
        String stageOrderNo = stageOrder.getStageOrderNo();
        String bank = stageOrder.getFund();
        if (fundConfigService.ifLightAsset(bank)) {
            try {
                CompletableFuture.runAsync(() -> {
                            try {
                                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                                this.syncLoanLockStage(stageOrder);
                            } catch (Exception e) {
                                log.warn("syncLoanLockStage异步执行失败，uid:{}, bank:{}, stageOrderNo:{}", uid, bank, stageOrderNo, e);
                                this.fallbackProcess(stageOrder, enableFallback);
                            } finally {
                                DbKeyThreadlocalStore.clearBankThreadLocal();
                            }
                        }, threadPoolTaskExecutor);
            } catch (RejectedExecutionException e) {
                log.warn("syncLoanLockStage任务提交被拒绝，uid:{}, bank:{}, stageOrderNo:{}", uid, bank, stageOrderNo, e);
                this.fallbackProcess(stageOrder, enableFallback);
            }
        }
    }

    public SyncLoanStageBo buildSyncLoanStageBo(StageOrder stageOrder) {
        return SyncLoanStageBo.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .bizSerial(UUID.randomUUID().toString())
                .bizSupport(BizSupportEnum.SYNC_LOAN)
                .stageOrderNo(stageOrder.getStageOrderNo())
                .build();
    }

    /**
     * 灰度内线程池处理失败，拉起业务流兜底处理
     * @param stageOrder 订单表数据
     * @param enableFallback 灰度内如果线程池执行任务失败是否拉起业务流做兜底
     */
    private void fallbackProcess(StageOrder stageOrder, boolean enableFallback) {
        if (!enableFallback) {
            return;
        }
        log.warn("syncLoanLockStage通过线程池执行失败，拉起业务流兜底处理。uid:{}, bank:{}, stageOrderNo:{}",
                stageOrder.getUid(), stageOrder.getFund(), stageOrder.getStageOrderNo());
        this.createSyncLoanLockStageBizFlow(stageOrder);
    }

    /**
     * 通过业务流执行还款计划的同步任务
     * @param stageOrder 订单表数据
     */
    private void createSyncLoanLockStageBizFlow(StageOrder stageOrder) {
        Map<String, String> syncRepayInfoBsKey = configs.getSyncLoanStageBsKey();
        String bsKey = syncRepayInfoBsKey.get(stageOrder.getFund());
        if (StringUtils.isNotBlank(bsKey)) {
            SyncLoanStageBo syncLoanStageBo = buildSyncLoanStageBo(stageOrder);
            bizFlowFactory.createBizFlow(bsKey, syncLoanStageBo.getBizSerial(), Maps.newHashMap(), syncLoanStageBo);
        }
    }

    /**
     * 是否切换至线程池运行
     * @param uid 用户id
     * @return boolean
     */
    private boolean enableSwitchToThreadPool(String uid) {
        return standardGrayChecker.support(
                SYNC_LOAN_LOCK_STAGE_GRAY_CHECKER_BUSINESS_TYPE,
                SYNC_LOAN_LOCK_STAGE_GRAY_CHECKER_CONFIG_KEY,
                uid,
                null);
    }

    /**
     * 1.根据订单从资方接口同步还款计划，更新 stage_plan, repay_plan, stage_order 表
     * 2.如果 repay_plan 有更新则同步额度信息并通知额度系统
     * @param stageOrder stage_order订单表数据
     */
    private void syncLoanLockStage(StageOrder stageOrder) {
        String uid = stageOrder.getUid();
        String stageOrderNo = stageOrder.getStageOrderNo();
        String bank = stageOrder.getFund();
        // 1.根据分期订单号生成同步锁的键
        String syncKey = String.format(PLAN_SYNC_PREFIX, stageOrderNo);
        boolean isLocked = false;
        try {
            // 2.获取分布式锁
            isLocked = distributedLock.tryLock(syncKey);
            if (!isLocked) {
                log.info("syncLoanLockStage同步还款计划获取分布式锁失败，结束同步。uid:{}，bank:{}，stageOrderNo:{}", uid, bank, stageOrderNo);
                return;
            }
            // 3.调用资方接口获取还款计划，同步分期计划成分（更新 stage_plan, repay_plan, stage_order 表）
            List<RepayPlanItemBo> repayPlanItemBos = commLightFundRepayPlanService.updatePlanBySyncPlan(bank, stageOrderNo);
            // 4.1.判断 repay_plan 是否有更新
            if (CollectionUtils.isEmpty(repayPlanItemBos)) {
                log.info("syncLoanLockStage与本地比较后无需同步还款计划，不需同步额度信息和通知额度系统。uid:{}，bank:{}，stageOrderNo:{}", uid, bank, stageOrderNo);
                return;
            }
            // 4.2. repay_plan 有更新，则同步额度信息并通知额度系统
            lightAssetsLimitService.limitSubmit(stageOrder);
            log.info("syncLoanLockStage同步还款计划及额度信息完成，uid:{}，bank:{}，stageOrderNo:{}", uid, bank, stageOrderNo);
        } catch (Exception e) {
            log.warn("syncLoanLockStage同步分期计划异常，uid:{}，bank:{}，stageOrderNo:{}", uid, bank, stageOrderNo, e);
            throw e;
        } finally {
            if (isLocked) {
                distributedLock.unlock(syncKey);
            }
        }
    }
}

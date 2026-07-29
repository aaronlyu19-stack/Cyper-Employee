package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 同步repay_plan_snapshot表数据
 *
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "syncRepayPlanSnapshotDataJob")
public class SyncRepayPlanSnapshotDataJob extends FundcoreJobExecutor {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ClearingRepayRepository clearingRepayRepository;

    @Override
    protected void executeInternal(String externalData) {

        Date fundRepayDateStart = null, fundRepayDateEnd = null;
        List<String> stageOrderNos = null;
        if (Strings.isNullOrEmpty(externalData)) {
            return;
        }

        log.info("syncRepayPlanSnapshotDataJob input param is {}", externalData);
        if (externalData.indexOf("-") > -1) {
            String[] split = externalData.split("-");
            if (split.length < 1) {
                log.info("syncRepayPlanSnapshotDataJob input externalData error");
                return;
            }
            fundRepayDateStart = DateUtils.stringToDate(split[0], DateStyle.YYYYMMDD);
            fundRepayDateEnd = DateUtils.stringToDate(split[1], DateStyle.YYYYMMDD);
        } else {
            String[] orders = externalData.split(",");
            stageOrderNos = Arrays.stream(orders).collect(Collectors.toList());
        }

        List<RepayPlanItemBo> actualAmountDiffPlan = repayPlanService.getActualAmountDiffPlan(DbKeyThreadlocalStore.getBankThreadLocal(), fundRepayDateStart, fundRepayDateEnd, stageOrderNos);
        if (CollectionUtils.isEmpty(actualAmountDiffPlan)) {
            log.info("syncRepayPlanSnapshotDataJob loan diff data is null.");
            return;
        }

        // 分期转为订单为key的map
        Map<String, List<RepayPlanItemBo>> stageOrderNoAndPlanMap = actualAmountDiffPlan.stream().collect(Collectors.groupingBy(RepayPlanItemBo::getStageOrderNo));
        stageOrderNoAndPlanMap.entrySet().forEach(entry -> {
            String stageOrderNo = entry.getKey();
            try {
                TimeUnit.MILLISECONDS.sleep(500);
            } catch (InterruptedException e) {
                log.warn("syncRepayPlanSnapshotDataJob sleep error.", e);
            }
            List<RepayPlanItemBo> updateRepayPlanItemBos = entry.getValue();
            List<Integer> updateRepayPlanNos = updateRepayPlanItemBos.stream().map(RepayPlanItemBo::getStageNo).collect(Collectors.toList());
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());

            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(repayPlanItemBos)) {
                    log.info("二清数据未同步");
                    return;
                }

                List<RepayPlanItemBo> updatePlanItemBos = repayPlanItemBos.stream().filter(bo -> updateRepayPlanNos.contains(bo.getStageNo()))
                        .map(bo -> {
                            RepayPlanItemBo itemBo = new RepayPlanItemBo();
                            BeanUtils.copyProperties(bo, itemBo);
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                            return itemBo;
                        })
                        .collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(updatePlanItemBos)) {
                    Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                    clearingRepayRepository.updateRepayPlanByDueAdjust(updatePlanItemBos, currRepayPlanItemBoMap);
                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        });
    }

}

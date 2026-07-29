package cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清还款调整 服务类
 **/
@Slf4j
@Service
public class ClearingFundRepayAdjustService {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    public void changeFundStatus(Map<Integer, RepayPlanItemBo> repayPlanItemBoMap, StageOrder stageOrder, NotifyResultBo notifyResult) {
        try {

            if (MapUtils.isEmpty(repayPlanItemBoMap)) {
                return;
            }
            Set<Integer> stageNoSet = repayPlanItemBoMap.keySet();

            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(repayPlanItemBos)) {
                    log.info("二清数据未同步");
                    return;
                }
                Set<Integer> settleStageSet = repayPlanItemBos.stream()
                        .filter(bo -> ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == bo.getFundStatus())
                        .map(RepayPlanItemBo::getStageNo)
                        .collect(Collectors.toSet());
                List<RepayPlanItemBo> updateRepayPlanItemBos = repayPlanItemBos.stream()
                        .filter(bo -> stageNoSet.contains(bo.getStageNo()) && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() != bo.getFundStatus())
                        .map(bo -> {
                            RepayPlanItemBo itemBo = new RepayPlanItemBo();
                            BeanUtils.copyProperties(bo, itemBo);
                            RepayPlanItemBo updateBo = repayPlanItemBoMap.get(bo.getStageNo());
                            itemBo.setFundStatus(updateBo.getFundStatus());
                            itemBo.setFundRepaidTime(updateBo.getFundRepaidTime());

                            return itemBo;
                        })
                        .collect(Collectors.toList());
                AtomicReference<Date> repayTime = new AtomicReference<>(new Date());
                if (!CollectionUtils.isEmpty(updateRepayPlanItemBos)) {

                    Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                    clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(updateRepayPlanItemBos, currRepayPlanItemBoMap);

                    updateRepayPlanItemBos.stream().filter(v -> ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == v.getFundStatus()).forEach(v -> {
                        StagePlan updateStagePlan = new StagePlan();
                        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                        updateStagePlan.setFundRepaidTime(v.getFundRepaidTime());
                        settleStageSet.add(v.getStageNo());
                        if (v.getStageNo().equals(stageOrder.getTotalStage())) {
                            repayTime.set(v.getFundRepaidTime());
                        }
                        stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, v.getStageOrderNo(), Arrays.asList(v.getStageNo()));
                    });
                }

                // 如果还款计划全部结清，则订单结清
                if (settleStageSet.size() == stageOrder.getTotalStage()) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setSettleUpAt(repayTime.get());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateOrder.setFundRepayTime(repayTime.get());
                    stageOrderService.updateOrderByOrderNoAndFundStatus(updateOrder, stageOrder.getStageOrderNo(), StageOrderStatus.LENDING.name());
                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清处理还款成功消息异常,{}", JSON.toJSONString(repayPlanItemBoMap), e);
        }
    }


}

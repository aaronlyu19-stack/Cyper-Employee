package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.bo.clearing.ClearingSparklingRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 还款成功流程处理类
 **/
@Slf4j
@Component
public class ClearingSparklingRepayPlanHandler extends AbstractClearingRepayHandler<ClearingSparklingRepayPlanContext> {

    /**
     * 还款成功 二清还款计划变更相关信息
     *
     * @param sparklingRepayPlanContext
     */
    @Override
    public void handle(ClearingSparklingRepayPlanContext sparklingRepayPlanContext) {
        SparklingRepayPlanDto repayPlanDto = sparklingRepayPlanContext.getRepayPlanDto();
        String bank = repayPlanDto.getBank();
        String stageOrderNo = repayPlanDto.getStageOrderNo();
        String lockKey = lockKey(bank, stageOrderNo);
        if (CollectionUtils.isEmpty(repayPlanDto.getAmountItemBos())) {
            return;
        }
        try {

            // 分布式锁
            distributedLock.lock(lockKey);

            // 根据配置 可支持的二清资方 做二清还款计划保存
            if (!supportBank(bank)) {
                return;
            }
            log.info("还款成功，二清Sparkling计算还款计划变更相关信息");
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

            // 获取当前的还款计划，获取期中对应期数的应还本金、利息等字段
            List<RepayPlanItemBo> currRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());

            Map<Integer, RepayPlanItemBo> currRepayMap = currRepayPlanList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));

            // 通过资方还款计划获取应还罚息、手续费等信息，进行入库参数组装
            List<RepayPlanItemBo> repayPlanItemList = repayPlanDto.getAmountItemBos().stream().map(buildItem(repayPlanDto, currRepayMap)).collect(Collectors.toList());

            // 更新还款计划为最新信息
            updateRepayPlan(repayPlanItemList,currRepayMap);

        } catch (Exception e) {
            log.warn("还款成功，二清处理异常", e);
            e.printStackTrace();
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 更新还款计划
     * @param repayPlanItemList
     * @param currRepayMap
     */
    private void updateRepayPlan(List<RepayPlanItemBo> repayPlanItemList, Map<Integer, RepayPlanItemBo> currRepayMap) {
        clearingRepayRepository.updateRepayPlanBySparklingRepay(repayPlanItemList, currRepayMap);
    }


    /**
     * 构建还款成功入库项参数
     *
     * @param repayPlanDto
     * @param currRepayMap
     * @return
     */
    public static Function<SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo, RepayPlanItemBo> buildItem(SparklingRepayPlanDto repayPlanDto, Map<Integer, RepayPlanItemBo> currRepayMap) {
        return (planAmountItemBo -> {
            RepayPlanItemBo currRepayPlanItemBo = currRepayMap.get(planAmountItemBo.getStageNo());

            RepayPlanItemBo itemBo = new RepayPlanItemBo();
            BeanUtils.copyProperties(currRepayPlanItemBo,itemBo);

            // 更新应结信息 只有灵活还款去累加
            Integer originalPrincipal = 0, originalInterest = 0, originTotalAmount = 0;
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(currRepayPlanItemBo.getAssetId())) {
                originalPrincipal = ObjectUtil.defaultIfNull(currRepayPlanItemBo.getRepaidPrincipal(), 0);
                originalInterest = ObjectUtil.defaultIfNull(currRepayPlanItemBo.getRepaidInterest(), 0);
                originTotalAmount = ObjectUtil.defaultIfNull(currRepayPlanItemBo.getRepaidTotalAmount(), 0);
            }

            itemBo.setRepaidPrincipal(originalPrincipal + ObjectUtil.defaultIfNull(planAmountItemBo.getPrincipal(), 0));
            itemBo.setRepaidInterest(originalInterest + ObjectUtil.defaultIfNull(planAmountItemBo.getInterest(), 0));
            itemBo.setRepaidPenalty(planAmountItemBo.getPenalty());
            itemBo.setRepaidBreachOverdue(planAmountItemBo.getBreachOverdue());
            itemBo.setRepaidBreachEarlySettle(planAmountItemBo.getBreachEarlySettle());
            itemBo.setRepaidFee(planAmountItemBo.getFee());
            itemBo.setRepaidCharge(planAmountItemBo.getCharge());
            // 本次应结总金额
            int repaidTotalAmount = IntegerMathUtil.add(planAmountItemBo.getPrincipal(),planAmountItemBo.getInterest(), planAmountItemBo.getPenalty(), planAmountItemBo.getBreachOverdue(),
                    planAmountItemBo.getBreachEarlySettle(), planAmountItemBo.getFee(), planAmountItemBo.getCharge());
            itemBo.setRepaidTotalAmount(originTotalAmount + repaidTotalAmount);
            itemBo.setRepaidDate(planAmountItemBo.getRepaidDate());
            itemBo.setDueLabel(repayPlanDto.getDueLabel());

            return itemBo;
        });
    }

    @Override
    public String bizType() {
        return ClearingBizType.SPARKLING_REPAY_PLAN.name();
    }

}

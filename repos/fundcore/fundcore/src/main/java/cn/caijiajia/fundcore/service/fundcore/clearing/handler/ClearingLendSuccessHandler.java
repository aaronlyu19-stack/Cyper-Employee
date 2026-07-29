package cn.caijiajia.fundcore.service.fundcore.clearing.handler;


import cn.caijiajia.fundcore.bo.clearing.ClearingLendTransContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.interest.accrual.InterestAccrualService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 放款成功 处理原始应还信息（本金、利息、保费、手续费）
 **/
@Slf4j
@Component
public class ClearingLendSuccessHandler extends AbstractClearingRepayHandler<ClearingLendTransContext> {

    @Autowired
    private InterestAccrualService interestAccrualService;

    @Autowired
    private CommonConfigs commonConfigs;

    /**
     * 放款成功 保存原始应还信息（本金、利息、保费、手续费）
     * @param lendTransContext
     */
    @Override
    public void handle(ClearingLendTransContext lendTransContext) {
        try {
            // 根据配置 可支持的二清资方 做二清还款计划保存
            if (!supportBank(lendTransContext.getBank())) {
                return;
            }
            log.info("放款成功，初始化二清还款计划");
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransContext.getStageOrderNo());
            // 根据资方还款计划组装的fundcore的还款计划对象
            List<StagePlan> stagePlans = lendTransContext.getStagePlans();
            List<RepayPlanStoreResult.RepayPlan> assetPlans = lendTransContext.getAssetPlans();
            if (CollectionUtils.isEmpty(stagePlans)) {
                stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            }
            boolean ifRepeat = false;
            if (CollectionUtils.isNotEmpty(repayPlanService.listRepayPlan(stageOrder.getId().longValue()))) {
                ifRepeat = true;
            }
            // 清理还款计划
            clearRepayPlan(stagePlans.get(0).getOrderId());

            // 同步还款计划到二清
            ClearingSyncPlanContext context = ClearingSyncPlanContext.builder()
                    .assetPlans(assetPlans)
                    .stageOrder(stageOrder)
                    .stagePlans(stagePlans)
                    .ifLend(true)
                    .ifRepeat(ifRepeat)
                    .loanLifeToken(lendTransContext.getLoanLifeToken())
                    .build();

            clearingSyncPlanService.syncPlan(context);

            // 放款成功后，根据配置计算放款日应计利息
            calculateLendDayAccrual(stageOrder, stagePlans);

        } catch (Exception e) {
            log.warn("放款成功，二清处理异常，{},{}",e,JSON.toJSONString(lendTransContext));
        }
    }

    /**
     * 查看是否已经存在记录，存在则清理掉
     * @param orderId
     */
    private void clearRepayPlan(Integer orderId) {
        repayPlanService.clearRepayPlan(orderId);
    }

    /**
     * 计算放款日应计利息
     * 根据配置判断哪些资方需要计算应计利息
     *
     * @param stageOrder 订单信息
     * @param stagePlans 分期计划列表
     */
    private void calculateLendDayAccrual(StageOrder stageOrder, List<StagePlan> stagePlans) {
        try {
            // 从配置中读取需要计算应计利息的资方列表
            if (CollectionUtils.isEmpty(commonConfigs.getInterestAccrualSupportFunds())
                    || !commonConfigs.getInterestAccrualSupportFunds().contains(stageOrder.getFund())) {
                return;
            }
            // 计算放款日应计利息
            interestAccrualService.calculateLendDayAccrual(stagePlans);
            log.info("放款日应计利息计算完成, stageOrderNo={}", stageOrder.getStageOrderNo());
        } catch (Exception e) {
            log.error("计算放款日应计利息异常, stageOrderNo={}", stageOrder.getStageOrderNo(), e);
        }
    }

    @Override
    public String bizType() {
        return ClearingBizType.LEND_SUCCESS.name();
    }
}

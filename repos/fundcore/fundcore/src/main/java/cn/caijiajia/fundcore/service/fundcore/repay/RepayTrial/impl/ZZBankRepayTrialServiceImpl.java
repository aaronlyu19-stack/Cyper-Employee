package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.interest.accrual.InterestAccrualService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 郑州银行提前结清试算实现
 *
 * <p>计算逻辑：
 * <ul>
 *   <li>本金：累加所有未结清分期的剩余本金（总本金 - 已还本金）</li>
 *   <li>利息：累加从上一期还款日次日（第1期从放款日次日）到提前结清日的所有应计利息</li>
 * </ul>
 *
 * <p>示例（假设在第2期提前结清）：
 * <pre>
 * 放款日：2025-11-25
 * 第1期：还款日 2025-12-25
 * 第2期：还款日 2026-01-25，在 2026-01-10 提前结清
 * 第3期：还款日 2026-02-25
 *
 * 计算逻辑：
 * - 第1期（已还清）：无需计算
 * - 第2期：
 *   本金 = 第2期剩余本金
 *   利息 = 2025-12-26（第1期还款日次日）到 2026-01-10（结清日）的应计利息
 * - 第3期：
 *   本金 = 第3期剩余本金
 *   利息 = 2026-01-26（第2期还款日次日）到 2026-01-10（结清日）的应计利息 = 0（因为还款日未到）
 * </pre>
 *
 * @author huchen
 * @date 2025/12/19
 */
@Service
@Slf4j
public class ZZBankRepayTrialServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private InterestAccrualService interestAccrualService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq request) {
        try {
            // 1. 加载基础数据
            TrialContext context = loadTrialContext(request);
            // 2. 计算提前结清金额（本金 + 应计利息）
            TrialResult result = calculateEarlySettleAmount(context);
            // 3. 构建返回结果
            return buildTrialResponse(request, result);
        } catch (Exception e) {
            log.warn("郑州银行提前结清试算异常, orderNo={}", request.getOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    /**
     * 加载试算上下文数据
     */
    private TrialContext loadTrialContext(CommonRepayTrialReq request) {
        // 获取订单信息
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(request.getOrderNo());
        if (stageOrder == null) {
            log.warn("订单不存在, orderNo={}", request.getOrderNo());
            throw CommonExceptionFactory.requestValidException;
        }
        // 获取分期计划列表
        String stageOrderNo = stageOrder.getStageOrderNo();
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        if (CollectionUtils.isEmpty(stagePlans)) {
            log.warn("未找到分期计划, stageOrderNo={}", stageOrderNo);
            throw CommonExceptionFactory.requestValidException;
        }

        // 获取还款计划列表（用于获取已还本金）
        List<RepayPlanItemBo> repayPlans = repayPlanService.listRepayPlan(stageOrderNo, stageOrder.getFund());

        // 构建还款计划Map，方便快速查找（O(1)复杂度）
        Map<Integer, RepayPlanItemBo> repayPlanMap = CollectionUtils.isEmpty(repayPlans) ?
                null : repayPlans.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, p -> p, (a, b) -> a));

        return new TrialContext(stageOrderNo, stageOrder, stagePlans, repayPlanMap, LocalDate.now());
    }

    /**
     * 计算提前结清金额
     */
    private TrialResult calculateEarlySettleAmount(TrialContext context) {
        TrialResult result = new TrialResult();
        for (StagePlan stagePlan : context.stagePlans) {
            // 跳过已结清的分期
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
                continue;
            }
            // 计算剩余本金
            int remainingPrincipal = calculateRemainingPrincipal(stagePlan, context.repayPlanMap);

            // 判断该分期是否已开始计息（避免在计算利息时才判断）
            if (!hasStartedAccrual(stagePlan, context)) {
                // 未开始计息的分期：只计算本金，利息为0
                result.addAmount(stagePlan.getStageNo(), remainingPrincipal, 0);
                log.debug("分期尚未开始计息, stageNo={}, repayDate={}, settleDate={}",
                        stagePlan.getStageNo(), stagePlan.getRepayDate(), context.settleDate);
                continue;
            }
            // 计算应计利息（从上一期还款日次日到结清日）
            int accumulatedInterest = calculateInterestForDateRange(
                    context.stageOrderNo, stagePlan, context.settleDate, context);
            // 累加金额
            result.addAmount(stagePlan.getStageNo(), remainingPrincipal, accumulatedInterest);
        }
        return result;
    }

    /**
     * 判断分期是否已开始计息
     *
     * @param stagePlan 分期计划
     * @param context 试算上下文
     * @return true-已开始计息，false-尚未开始
     */
    private boolean hasStartedAccrual(StagePlan stagePlan, TrialContext context) {
        Integer currentStageNo = stagePlan.getStageNo();

        // 第1期：从放款日开始计息，必然已开始
        if (currentStageNo == 1) {
            return true;
        }

        // 其他期：判断上一期还款日是否已到
        StagePlan previousStagePlan = findStagePlanByStageNo(context.stagePlans, currentStageNo - 1);
        if (previousStagePlan == null || previousStagePlan.getRepayDate() == null) {
            return false;
        }

        LocalDate previousRepayDate = DateUtils.date2LocalDate(previousStagePlan.getRepayDate());
        // 如果上一期还款日在结清日之后，说明该期尚未开始计息
        return !previousRepayDate.isAfter(context.settleDate);
    }

    /**
     * 计算指定日期范围内的应计利息
     *
     * <p>计算规则：
     * <ul>
     *   <li>第1期：从放款日次日到结清日（或当期还款日）</li>
     *   <li>其他期：从上一期还款日次日到结清日（或当期还款日）</li>
     * </ul>
     *
     * @param stageOrderNo 分期订单号
     * @param stagePlan 当前分期计划
     * @param settleDate 结清日期
     * @param context 试算上下文（包含所有分期计划）
     * @return 应计利息金额（单位：分）
     */
    private int calculateInterestForDateRange(String stageOrderNo, StagePlan stagePlan,
                                               LocalDate settleDate, TrialContext context) {
        try {
            // 1. 确定计算开始日期
            LocalDate startDate = determineStartDate(stagePlan, context);
            if (startDate == null) {
                log.warn("无法确定应计利息起始日期, stageOrderNo={}, stageNo={}",
                         stageOrderNo, stagePlan.getStageNo());
                return 0;
            }
            // 2. 确定计算结束日期（取结清日和还款日的较小值）
            LocalDate endDate = determineEndDate(stagePlan, settleDate);
            if (endDate == null) {
                return 0;
            }

            // 3. 查询日期范围内的累计应计利息
            return interestAccrualService.getAccumulatedInterestByDateRange(
                    stageOrderNo, stagePlan.getStageNo(), startDate, endDate);
        } catch (Exception e) {
            log.error("计算应计利息异常, stageOrderNo={}, stageNo={}",
                      stageOrderNo, stagePlan.getStageNo(), e);
            return 0;
        }
    }

    /**
     * 确定应计利息计算的开始日期
     *
     * <p>计算规则：
     * <ul>
     *   <li>第1期：从放款日（bizDate）当天开始</li>
     *   <li>其他期：从上一期还款日次日开始</li>
     * </ul>
     *
     * @param currentStagePlan 当前分期计划
     * @param context 试算上下文
     * @return 开始日期
     */
    private LocalDate determineStartDate(StagePlan currentStagePlan, TrialContext context) {
        Integer currentStageNo = currentStagePlan.getStageNo();
        // 如果是第1期，从放款日当天开始
        if (currentStageNo == 1) {
            Date bizDate = context.stageOrder.getBizDate();
            return DateUtils.date2LocalDate(bizDate);
        }

        // 如果不是第1期，从上一期的还款日次日开始
        StagePlan previousStagePlan = findStagePlanByStageNo(context.stagePlans, currentStageNo - 1);
        if (previousStagePlan == null) {
            log.warn("未找到上一期分期计划, stageOrderNo={}, currentStageNo={}",
                     context.stageOrderNo, currentStageNo);
            return null;
        }
        Date previousRepayDate = previousStagePlan.getRepayDate();
        if (previousRepayDate == null) {
            log.warn("上一期还款日期为空, stageOrderNo={}, previousStageNo={}",
                     context.stageOrderNo, currentStageNo - 1);
            return null;
        }

        LocalDate previousRepayLocalDate = DateUtils.date2LocalDate(previousRepayDate);
        return previousRepayLocalDate.plusDays(1);
    }

    /**
     * 确定应计利息计算的结束日期
     * 取结清日和当前期还款日的较小值
     *
     * @param stagePlan 分期计划
     * @param settleDate 结清日期
     * @return 结束日期
     */
    private LocalDate determineEndDate(StagePlan stagePlan, LocalDate settleDate) {
        Date repayDate = stagePlan.getRepayDate();
        if (repayDate == null) {
            log.warn("还款日期为空, stageOrderNo={}, stageNo={}",
                     stagePlan.getStageOrderNo(), stagePlan.getStageNo());
            return settleDate;  // 如果还款日为空，使用结清日
        }

        LocalDate repayLocalDate = DateUtils.date2LocalDate(repayDate);

        // 返回较小的日期（结清日和还款日的较小值）
        return settleDate.isBefore(repayLocalDate) ? settleDate : repayLocalDate;
    }

    /**
     * 根据期数查找分期计划
     *
     * @param stagePlans 分期计划列表
     * @param stageNo 期数
     * @return 分期计划，如果未找到返回null
     */
    private StagePlan findStagePlanByStageNo(List<StagePlan> stagePlans, int stageNo) {
        if (CollectionUtils.isEmpty(stagePlans)) {
            return null;
        }
        return stagePlans.stream()
                .filter(plan -> plan.getStageNo() != null && plan.getStageNo() == stageNo)
                .findFirst()
                .orElse(null);
    }

    /**
     * 计算剩余未还本金
     */
    private int calculateRemainingPrincipal(StagePlan stagePlan, Map<Integer, RepayPlanItemBo> repayPlanMap) {
        int totalPrincipal = stagePlan.getPrincipal() != null ? stagePlan.getPrincipal() : 0;
        // 从还款计划中获取已还本金
        int paidPrincipal = 0;
        if (repayPlanMap != null && repayPlanMap.containsKey(stagePlan.getStageNo())) {
            RepayPlanItemBo repayPlan = repayPlanMap.get(stagePlan.getStageNo());
            paidPrincipal = repayPlan.getRepaidPrincipal() != null ? repayPlan.getRepaidPrincipal() : 0;
        }
        return Math.max(totalPrincipal - paidPrincipal, 0);
    }

    /**
     * 构建试算响应结果
     */
    private CommonRepayTrialResp buildTrialResponse(CommonRepayTrialReq request, TrialResult result) {
        return CommonRepayTrialResp.builder()
                .orderNo(request.getOrderNo())
                .repayAmount(result.getTotalAmount())
                .bank(request.getBank())
                .balanceItemList(result.balanceItemList)
                .build();
    }

    /**
     * 构建分期还款明细
     */
    private CommonRepayTrialResp.BalanceItemPlan buildBalanceItemPlan(int stageNo, int principal, int interest) {
        int totalAmount = principal + interest;

        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), totalAmount)
        );

        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(stageNo)
                .balanceItems(balanceItems)
                .currentItems(balanceItems)
                .build();
    }

    /**
     * 试算上下文数据
     */
    private static class TrialContext {
        final String stageOrderNo;
        final StageOrder stageOrder;
        final List<StagePlan> stagePlans;
        final Map<Integer, RepayPlanItemBo> repayPlanMap;
        final LocalDate settleDate;

        TrialContext(String stageOrderNo, StageOrder stageOrder, List<StagePlan> stagePlans,
                     Map<Integer, RepayPlanItemBo> repayPlanMap, LocalDate settleDate) {
            this.stageOrderNo = stageOrderNo;
            this.stageOrder = stageOrder;
            this.stagePlans = stagePlans;
            this.repayPlanMap = repayPlanMap;
            this.settleDate = settleDate;
        }
    }

    /**
     * 试算结果
     */
    private class TrialResult {
        int totalPrincipal = 0;
        int totalInterest = 0;
        final List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = new ArrayList<>();

        void addAmount(int stageNo, int principal, int interest) {
            this.totalPrincipal += principal;
            this.totalInterest += interest;
            this.balanceItemList.add(buildBalanceItemPlan(stageNo, principal, interest));
        }

        int getTotalAmount() {
            return totalPrincipal + totalInterest;
        }
    }
}

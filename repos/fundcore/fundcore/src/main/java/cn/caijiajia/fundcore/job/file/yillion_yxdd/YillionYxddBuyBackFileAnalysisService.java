package cn.caijiajia.fundcore.job.file.yillion_yxdd;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author huchen
 */
@Slf4j
@Service
public class YillionYxddBuyBackFileAnalysisService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    private static final String SEPARATOR = "|";
    private static final String PENALTY_INTEREST_RATE = "0.2399";
    private static final String RATE = "23.99";
    private static final String ZERO = "0";
    private static final String PRODUCT_ID = "YDSHUHQD";
    private static final String BUY_BACK = "buyback";
    private static final String ADV_SETTLE = "ADV_SETTLE";
    private static final String REPAY_CURR = "REPAY_CURR";
    private static final String RECOVER_REPAY = "RECOVER_REPAY";
    private static final String REPAY_CURR_SETTLE = "REPAY_CURR_SETTLE";
    private static final String OVER_DUE_REPAY = "OVER_DUE_REPAY";
    private static final List<String> ASSET_ID = Arrays.asList("YILLION_ZHX_YXDD", "YLYXBANK_ZHX");

    /**
     * 捞出客账结清的数据，遍历数据处理
     *
     * @param bank
     * @param executeDate
     * @return
     */
    public List<String> getSourceData(String bank, Date executeDate) {
        List<String> resultList = new ArrayList<>();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundEqualTo(bank)
                .andAssetIdIn(ASSET_ID)
                .andHbStatusEqualTo(BankPlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeBetween(executeDate, new DateTime(executeDate).plusDays(1).toDate());
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return Lists.newArrayList();
        }
        Map<String, List<StagePlan>> resultMap = stagePlans.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
        resultMap.forEach((key, value) -> resultList.addAll(buildResult(key, value)));
        return resultList;
    }

    private List<String> buildResult(String orderNo, List<StagePlan> stagePlans) {
        log.info("开始处理数据，当前订单号为：{}", orderNo);
        List<String> result = Lists.newArrayList();
        List<String> overDueResult = Lists.newArrayList();
        List<String> settleResult = Lists.newArrayList();
        List<String> otherResult = Lists.newArrayList();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        StagePlan maxStagePlan = stagePlans.stream().max(Comparator.comparing(StagePlan::getStageNo)).get();
        RepayPlanItemBo repayPlan = repayPlanService.getRepayPlanByOrderNo(orderNo, order.getTotalStage());
        boolean isSettle = Objects.equals(order.getTotalStage(), maxStagePlan.getStageNo())
                && Objects.equals(StageOrderStatus.PAY_OFF.name(), order.getHbStatus());
        boolean isBuyBuck = BUY_BACK.equalsIgnoreCase(repayPlan.getActualLabel());
        List<StagePlan> overDueStagePlans = stagePlans.stream()
                .filter(stagePlan -> Objects.equals(getRepayType(stagePlan), "E")).collect(toList());
        // 逾期的分期 进行拆分处理
        if (CollectionUtils.isNotEmpty(overDueStagePlans)) {
            overDueResult = overDueStagePlans.stream()
                    .map(overDueStagePlan -> buildLine(order, overDueStagePlan, isBuyBuck, true)).collect(toList());
            stagePlans.removeAll(overDueStagePlans);
        }
        // 结清的分期 合并处理
        if (isSettle && CollectionUtils.isNotEmpty(stagePlans)) {
            settleResult.add(buildAdvanceLine(order, stagePlans, isBuyBuck));
        } // 其他的分期
        else if (CollectionUtils.isNotEmpty(stagePlans)) {
            otherResult = stagePlans.stream()
                    .map(stagePlan -> buildLine(order, stagePlan, isBuyBuck, false)).collect(toList());
        }
        result.addAll(overDueResult);
        result.addAll(settleResult);
        result.addAll(otherResult);
        return result;
    }

    /**
     * 构建提前结清还款明细
     *
     * @param stageOrder
     * @param stagePlans
     * @return
     */
    private String buildAdvanceLine(StageOrder stageOrder, List<StagePlan> stagePlans, boolean isBuyBuck) {
        StagePlan minStageNoPlan = stagePlans.stream().min(Comparator.comparing(StagePlan::getStageNo)).get();
        List<Integer> stageNoLists = stagePlans.stream().map(StagePlan::getStageNo).collect(toList());
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetails(stageOrder.getStageOrderNo(), stageNoLists);
        StringBuilder sb = new StringBuilder();
        // 实际还款日期
        sb.append(DateUtils.dateToString(minStageNoPlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 产品编码
        sb.append(PRODUCT_ID).append(SEPARATOR).append(SEPARATOR);
        // 借据号
        sb.append(stageOrder.getLoanReceiptNo()).append(SEPARATOR);
        // 还款期数号
        sb.append(minStageNoPlan.getStageNo()).append(SEPARATOR);
        // 贷款本金
        sb.append(MoneyUtil.fen2Yuan(stageOrder.getAmount())).append(SEPARATOR);
        // 到期日期
        sb.append(DateUtils.dateToString(minStageNoPlan.getRepayDate(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 结清日期
        sb.append(DateUtils.dateToString(minStageNoPlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 应还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum())).append(SEPARATOR);
        // 应还利息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum())).append(SEPARATOR);
        // 应还罚息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum())).append(SEPARATOR);
        // 应还担保费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum())).append(SEPARATOR);
        // 信用评估费
        sb.append(ZERO).append(SEPARATOR);
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum())).append(SEPARATOR);
        // 其他费用
        sb.append(ZERO).append(SEPARATOR);
        // 应还总金额
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getRepayAmount).sum())).append(SEPARATOR);
        // 实还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum())).append(SEPARATOR);
        // 实还利息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum())).append(SEPARATOR);
        // 实还罚息
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum())).append(SEPARATOR);
        // 实还担保费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum())).append(SEPARATOR);
        // 信用评估费
        sb.append(ZERO).append(SEPARATOR);
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum())).append(SEPARATOR);
        // 其他费用
        sb.append(ZERO).append(SEPARATOR);
        // 实还总金额
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum())).append(SEPARATOR);
        // 还款类型
        sb.append(isBuyBuck ? RECOVER_REPAY : ADV_SETTLE).append(SEPARATOR);
        // 实还日期
        sb.append(DateUtils.dateToString(minStageNoPlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 利息利率
        sb.append(getRealRate(stageOrder.getInterestRate())).append(SEPARATOR);
        // 罚息利率
//        sb.append(PENALTY_INTEREST_RATE);
        return sb.toString();
    }

    /**
     * 构建还款明细（提前还当期，正常，逾期，回购后）
     *
     * @param stageOrder
     * @param stagePlan
     * @param isBuyBuck
     * @param isOverDue
     * @return
     */
    private String buildLine(StageOrder stageOrder, StagePlan stagePlan, boolean isBuyBuck, boolean isOverDue) {
        boolean isAdvance = "A".equals(getRepayType(stagePlan));
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetails(stageOrder.getStageOrderNo(), Lists.newArrayList(stagePlan.getStageNo()));
        StringBuilder sb = new StringBuilder();
        // 实际还款日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 产品编码
        sb.append(PRODUCT_ID).append(SEPARATOR).append(SEPARATOR);
        // 借据号
        sb.append(stagePlan.getLoanReceiptNo()).append(SEPARATOR);
        // 还款期数号
        sb.append(stagePlan.getStageNo()).append(SEPARATOR);
        // 贷款本金
        sb.append(MoneyUtil.fen2Yuan(stageOrder.getAmount())).append(SEPARATOR);
        // 到期日期
        sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 结清日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 应还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum())).append(SEPARATOR);
        // 应还利息
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum()) : MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(SEPARATOR);
        // 应还罚息
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum()) : 0).append(SEPARATOR);
        // 应还担保费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum())).append(SEPARATOR);
        // 信用评估费
        sb.append(ZERO).append(SEPARATOR);
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum())).append(SEPARATOR);
        // 其他费用
        sb.append(ZERO).append(SEPARATOR);
        // 应还总金额
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getRepayAmount).sum()) :
                getRealAmount(stagePlan, repayDetailLogs)).append(SEPARATOR);
        // 实还本金
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum())).append(SEPARATOR);
        // 实还利息
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum()) : MoneyUtil.fen2Yuan(stagePlan.getInterest())).append(SEPARATOR);
        // 实还罚息
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getFee).sum()) : 0).append(SEPARATOR);
        // 实还担保费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum())).append(SEPARATOR);
        // 信用评估费
        sb.append(ZERO).append(SEPARATOR);
        // 手续费
        sb.append(MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum())).append(SEPARATOR);
        // 其他费用
        sb.append(ZERO).append(SEPARATOR);
        // 实还总金额
        sb.append(isBuyBuck ? MoneyUtil.fen2Yuan(repayDetailLogs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum()) :
                getRealAmount(stagePlan, repayDetailLogs)).append(SEPARATOR);
        // 还款类型
        sb.append(isBuyBuck ? RECOVER_REPAY : isOverDue ? OVER_DUE_REPAY : isAdvance ? REPAY_CURR_SETTLE : REPAY_CURR).append(SEPARATOR);
        // 实还日期
        sb.append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SEPARATOR);
        // 利息利率
        sb.append(stageOrder.getInterestRate().divide(new BigDecimal(100), 4, RoundingMode.HALF_UP)).append(SEPARATOR);
        // 罚息利率
        return sb.toString();
    }

    private String getRealAmount(StagePlan plan, List<RepayDetailLog> repayDetailLogs) {
        int warrantyFee = repayDetailLogs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum();
        return MoneyUtil.fen2YuanString(warrantyFee + plan.getPrincipal() + plan.getInterest());
    }

    /**
     * 判断当前还款类型 (逾期 当期 提前)
     *
     * @param stagePlan
     */
    private String getRepayType(StagePlan stagePlan) {
        Date repayDate = stagePlan.getRepayDate();
        Date hbRepaidTime = stagePlan.getHbRepaidTime();
        LocalDate repayDateLocalDate = LocalDateUtils.dateToLocalDate(repayDate);
        LocalDate hbRepaidTimeLocalDate = LocalDateUtils.dateToLocalDate(hbRepaidTime);
        if (repayDateLocalDate.isBefore(hbRepaidTimeLocalDate)) {
            return "E";
        }
        if (repayDateLocalDate.isAfter(hbRepaidTimeLocalDate)) {
            return "A";
        }
        return "N";
    }

    private String getRealRate(BigDecimal interestRate) {
        return interestRate.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP).toString();
    }
}

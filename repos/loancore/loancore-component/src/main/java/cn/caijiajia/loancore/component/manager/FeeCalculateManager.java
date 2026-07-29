//package cn.caijiajia.loancore.component.manager;
//
//import cn.caijiajia.loancore.common.type.PenCalcAmtType;
//import cn.caijiajia.loancore.common.util.DateUtil;
//import cn.caijiajia.loancore.component.bo.common.TermBO;
//import cn.caijiajia.loancore.config.parameter.bean.PenParameter;
//import cn.caijiajia.loancore.config.parameter.type.PenRateType;
//import cn.caijiajia.loancore.config.parameter.type.PenTerminalType;
//import cn.caijiajia.loancore.function.util.IntegerUtil;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDate;
//
///**
// * <pre>
// * 息费计算管理器
// * </pre>
// *
// * @author wangtaotao
// * @date 2024/10/10
// */
//@Slf4j
//@Component
//public class FeeCalculateManager {
//
//    /**
//     * 计算计提罚息
//     *
//     * @param term
//     * @param startTime
//     * @param businessDate
//     * @param penParameter
//     * @return
//     */
//    public Integer calculatorAccrualPen(TermBO term, LocalDate startTime, LocalDate businessDate, PenParameter penParameter) {
//        final String termId = term.getTermId();
//        // 检查订单状态
//        if (term.getTermStatus().isEnd()) {
//            log.info("{}:分期已结束，无需计算罚息", termId);
//            return IntegerUtil.ZERO;
//        }
//        // 检查是否逾期
//        final Integer overdueDays = DateUtil.betweenDays(term.getPmtDueDate(), businessDate);
//        if (overdueDays <= 0) {
//            log.info("{}:分期未逾期，无需计算罚息", termId);
//            return IntegerUtil.ZERO;
//        }
//        // 检查是否停息停费
//        if (this.checkPenTerminal(term, penParameter, overdueDays)) {
//            log.info("{}:分期已停息停费，无需计算罚息", termId);
//            return IntegerUtil.ZERO;
//        }
//        // 罚息计算天数
//        final Integer penCalcDay = this.getPenCalcDay(term, startTime, businessDate);
//        // 罚息计算金额
//        final Integer penCalcAmt = this.getPenCalcAmt(term, penParameter);
//        // 罚息利率
//        final BigDecimal penRate = this.getPenRate(penParameter);
//        if (penCalcDay <= 0 || penCalcAmt <= 0 || penRate.compareTo(BigDecimal.ZERO) <= 0) {
//            log.warn("{}:罚息计算条件不满足，无需计算罚息, penCalcDay-{}, penCalcAmt-{}, penRate-{}", termId, penCalcDay, penCalcAmt, penRate);
//            return IntegerUtil.ZERO;
//        }
//        // 计算罚息
//        final Integer acruPen = this.calcAcruAmt(new BigDecimal(penCalcAmt), penRate, penCalcDay);
//        log.info("{}:罚息计算结果, penCalcDay-{}, penCalcAmt-{}, penRate-{}, acruPen-{}", termId, penCalcDay, penCalcAmt, penRate, acruPen);
//        return acruPen;
//    }
//
//    /**
//     * 计算增量累计金额
//     *
//     * @param baseAmt
//     * @param rate
//     * @param days
//     * @return
//     */
//    public Integer calcAcruAmt(BigDecimal baseAmt, BigDecimal rate, Integer days) {
//        return (baseAmt.multiply(rate).multiply(BigDecimal.valueOf(days))).setScale(IntegerUtil.ZERO, RoundingMode.HALF_UP).intValue();
//    }
//
//    /**
//     * 获取罚息利率
//     *
//     * @param penParameter
//     * @return
//     */
//    private BigDecimal getPenRate(PenParameter penParameter) {
//        if (PenRateType.FIX.equals(penParameter.getPenRateType())) {
//            return penParameter.getFixPenDayRate();
//        }
//        // TODO: 2024/10/10 浮动利率
//        return BigDecimal.ZERO;
//    }
//
//    /**
//     * 检查是否停息停费
//     * 1. 分期上停息停费表示
//     * 2. 账务配置停息停费条件满足
//     *
//     * @param term
//     * @param penParameter
//     * @param overdueDays
//     * @return
//     */
//    private boolean checkPenTerminal(TermBO term, PenParameter penParameter, Integer overdueDays) {
//        if (term.getTermDealType() != null && !term.getTermDealType().isAcruPen()) {
//            return true;
//        }
//        if (PenTerminalType.OVER_DUE_DAYS.equals(penParameter.getPenTerminalType())
//                && penParameter.getPenTerminalValue().compareTo(String.valueOf(overdueDays)) < 0) {
//            return true;
//        }
//        if (PenTerminalType.OVER_DUE_STAGE.equals(penParameter.getPenTerminalType())
//                && penParameter.getPenTerminalValue().compareTo(term.getOverdueStage().name()) <= 0) {
//            return true;
//        }
//        return false;
//    }
//
//    /**
//     * 获取罚息计算天数
//     * 罚息计算开始时间: MAX(订单到期日，业务开始时间)
//     * 罚息计算结束时间: 当前时间
//     * 解锁时间是在当天日切之前的，当天罚息不出
//     *
//     * @param term
//     * @param startTime
//     * @param businessDate
//     * @return
//     */
//    private Integer getPenCalcDay(TermBO term, LocalDate startTime, LocalDate businessDate) {
//        // 罚息开始时间
//        LocalDate beginPenDate = startTime.compareTo(term.getPmtDueDate()) >= 0 ? startTime : term.getPmtDueDate();
//        // 实际补罚息天数
//        Integer actualPenDays = DateUtil.betweenDays(beginPenDate, businessDate);
//        // TODO: 2024/10/10 解锁时间是在当天日切之前的，当天罚息不出
//        return actualPenDays;
//    }
//
//    /**
//     * 计算罚息计算金额
//     * 根据账务罚息配置获取对应金额
//     *
//     * @param term
//     * @param penParameter
//     * @return
//     */
//    private Integer getPenCalcAmt(TermBO term, PenParameter penParameter) {
//        Integer baseAmt = IntegerUtil.ZERO;
//        if (PenCalcAmtType.TERM_UNPAID_PRINCIPAL.equals(penParameter.getPenCalcAmtType())) {
//            baseAmt = term.getUnpaidPrincipal();
//        }
//        if (PenCalcAmtType.TERM_UNPAID_PRINCIPAL_INTEREST.equals(penParameter.getPenCalcAmtType())) {
//            baseAmt = term.getUnpaidPrincipal() + term.getUnpaidInterest();
//        }
//        return baseAmt;
//    }
//}

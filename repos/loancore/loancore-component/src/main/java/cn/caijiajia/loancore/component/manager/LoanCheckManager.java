package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubTermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.loancore.function.util.IntegerUtil.*;

/**
 * <pre>
 * 订单校验管理器
 * </pre>
 * Created by wangtaotao on 2024/6/25.
 */
@Component
public class LoanCheckManager {

    @Autowired
    private LogMonitorService logMonitorService;


    /**
     * 不允许出现负值的金额类型列表
     */
    private static final List<ComponentAmountType> NOT_NEGATIVE_AMT_TYPE_LIST = Lists.newArrayList(ComponentAmountType.ORIG
            , ComponentAmountType.SCHD
            , ComponentAmountType.COUPON
            , ComponentAmountType.PAID
            , ComponentAmountType.UNPAID
            , ComponentAmountType.OVER_PAY
            , ComponentAmountType.RETURN
    );

    /**
     * 借据与还款计划校验
     *
     * @param loan        借据对象
     * @param allTermList 还款计划集合 必须包含订单下全部集合
     */
    public void checkLoan(LoanDO loan, List<TermDO> allTermList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(allTermList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        ExceptionUtils.checkArgumentWithExtraMsg(loan.getLoanTerm() == allTermList.size(), ErrorResponseEnum.Loan_TERM_COUNT_CHECK_ERROR,
                loan.getBillNo() + "," + allTermList.size());
        // 校验还款计划金额
        checkTermAmtList(allTermList);
        // 校验还款日
        checkDueDate(loan, allTermList);
        // 校验订单和分期金额数据平衡 - 传入是否冲销标识
        boolean isReversed = LoanStatus.R.equals(loan.getLoanStatus());
        this.checkLoanAmt(loan, allTermList, isReversed);
        // 费率校验
        checkRate(loan, allTermList);
    }

    private void checkRate(LoanDO loan, List<TermDO> termList) {
        BigDecimal realRate = FeeFunctionUtils.calcIRR(loan.getLoanPrin(), termList.stream().map(TermDO::getSchdTotalAmt).collect(Collectors.toList()));
        // TODO 账期制产品按此算法有可能会超36
        if (FeeFunctionUtils.overUpperLimit(realRate)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_OVER_UPPER_LIMIT,
                    String.format("%s,%s借款分期反算年化超36,「 realAnnualFeeRateL:%s 」", loan.getBillNo(), loan.getProductCd(), realRate), loan);
        }
    }

    private void checkDueDate(LocalDate withDrawDate, Map<Integer, LocalDate> termDueDates) {
        LocalDate lastDueDate = withDrawDate;
        for (int termNo = 1; termNo <= termDueDates.size(); termNo++) {
            LocalDate thisDueDate = termDueDates.get(termNo);
            ExceptionUtils.checkArgumentWithExtraMsg(thisDueDate.isAfter(lastDueDate), ErrorResponseEnum.Loan_TERM_DUE_DATE_CHECK_ERROR,
                    String.format("%s的还款日期%s小于等于前一期还款日期%s", termNo, thisDueDate, lastDueDate));
            lastDueDate = thisDueDate;
        }
    }

    private void checkDueDate(LoanDO loan, List<TermDO> termList) {
        termList.sort(Comparator.comparing(TermDO::getTermNo));
        Map<Integer, LocalDate> termDueDates = termList.stream().collect(Collectors.toMap(TermDO::getTermNo, TermDO::getPmtDueDate));
        checkDueDate(loan.getWithdrawDate(), termDueDates);
    }

    /**
     * 还款计划校验
     */
    private void checkTermAmt(TermDO term) {
        // 负数校验
        this.negativeCheck(term, term.getTermId());
        // 成分自平衡校验
        this.checkOrigAmt(term, term.getTermId());

        // 汇总金额校验： AMOUNT = 各成分金额之和
        checkSumAmt(term);
    }

    private void checkSumAmt(TermDO term) {
        // AMOUNT值公式自平衡校验
        // 校验原始金额
        int origAmtSum = sum(term.getSchdTotalAmt(), term.getAdjAmt(), term.getCoupAmt());
        ExceptionUtils.checkArgument(origAmtSum == null2Zero(term.getOrigSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s原始应还金额公式自平衡校验异常,amt:%s,计算:%s", term.getTermId(), term.getOrigSchdAmt(), origAmtSum));
        // 校验应还总金额
        int schdTotalAmtSum = sum(term.getPaidAmt(), term.getUnpaidAmt(), term.getRefundPrin(), term.getRefundInt(), term.getRefundGuarFee(), negative(term.getReturnDepositBal()));
        ExceptionUtils.checkArgument(schdTotalAmtSum == null2Zero(term.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s应还金额公式自平衡校验异常,amt:%s,计算:%s", term.getTermId(), term.getSchdTotalAmt(), schdTotalAmtSum));
        // 汇总校验
        // 校验原始总金额
        int origAmt = getSumAmt(term, ComponentAmountType.ORIG);
        ExceptionUtils.checkArgument(origAmt == null2Zero(term.getOrigSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s原始应还金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getOrigSchdAmt(), origAmt));
        // 校验应还总金额
        int schdAmtSum = getSumAmt(term, ComponentAmountType.SCHD);
        ExceptionUtils.checkArgument(schdAmtSum == null2Zero(term.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s应还金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getSchdTotalAmt(), schdAmtSum));
        // 校验未还金额
        int unpaidAmtSum = getSumAmt(term, ComponentAmountType.UNPAID);
        ExceptionUtils.checkArgument(unpaidAmtSum == null2Zero(term.getUnpaidAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s未还总金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getUnpaidAmt(), unpaidAmtSum));
        // 校验优惠金额
        int couponAmtSum = getSumAmt(term, ComponentAmountType.COUPON);
        ExceptionUtils.checkArgument(couponAmtSum == null2Zero(term.getCoupAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s优惠金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getCoupAmt(), couponAmtSum));
        // 校验已还金额
        int paidAmtSum = getSumAmt(term, ComponentAmountType.PAID);
        ExceptionUtils.checkArgument(paidAmtSum == null2Zero(term.getPaidAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s已还总金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getPaidAmt(), paidAmtSum));
        // 校验调整金额
        int adjAmtSum = getSumAmt(term, ComponentAmountType.ADJUST);
        ExceptionUtils.checkArgument(adjAmtSum == null2Zero(term.getAdjAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s调整金额不平衡,amt:%s,计算:%s", term.getTermId(), term.getAdjAmt(), adjAmtSum));

        // 校验应还金额
        this.checkSchdAmt(term);
    }

    /**
     * 计算各成分汇总金额
     *
     * @param term       金额对象
     * @param amountType 金额类型
     * @return 各成分汇总金额
     */
    private static int getSumAmt(TermDO term, ComponentAmountType amountType) {
        return TermComponentType.getTermSumComponent().stream().mapToInt(termComponentType -> LoanAmtReflectionUtil.getTermIntAmt(term, termComponentType, amountType)).sum();
    }

    /**
     * 还款计划校验
     */
    private void checkTermAmt(TermBO term) {
        // 负值校验
        this.negativeCheck(term, term.getTermId());
        // 成分自平衡校验
        this.checkOrigAmt(term, term.getTermId());
    }

    /**
     * 负值校验
     *
     * @param term   待校验对象
     * @param termId 分期号
     */
    private void negativeCheck(Object term, String termId) {
        Arrays.stream(TermComponentType.values()).forEach(componentType -> {
            NOT_NEGATIVE_AMT_TYPE_LIST.forEach(amtType -> {
                int amt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, amtType);
                ExceptionUtils.checkArgument(notLessThanZero(amt), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("%s金额为负值,%s,%s:%s", termId, componentType, amtType, amt));
            });
        });
    }

    /**
     * 校验原始应还是否为负值
     * 校验原始金额是否平衡
     * 原始值: 原始 = 应还 + 调账 + 优惠
     * 应还值: 应还 = 已还 + 未还 + 退货 - 溢缴(本金)
     */
    private void checkOrigAmt(Object term, String termId) {
        TermComponentType.getTermSumComponent()
                .forEach(componentType -> {
                    int origAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.ORIG);
                    int schdAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.SCHD);
                    int adjAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.ADJUST);
                    int coupAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.COUPON);
                    int paidAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.PAID);
                    int unpaidAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.UNPAID);
                    int returnAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.RETURN);
                    int overPayAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.OVER_PAY);

                    int sumOrig = sum(schdAmt, adjAmt, coupAmt);
                    // 原始 = 应还 + 调整 + 优惠
                    ExceptionUtils.checkArgument(origAmt == sumOrig, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("%s原始金额公式计算不平衡:%s,实际：%s，计算：%s", termId, componentType, origAmt, sumOrig));
                    int sumSchd = sum(paidAmt, unpaidAmt, returnAmt, -overPayAmt);
                    // 应还 = 已还 + 未还 + 退货 - 溢缴
                    ExceptionUtils.checkArgument(schdAmt == sumSchd, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("%s应还金额公式计算不平衡:%s,实际：%s，计算：%s", termId, componentType, schdAmt, sumSchd));
                });
    }

    /**
     * 校验订单放款本金与分期总本金是否一致
     * 校验订单与分期应还总金额是否一致
     * 校验订单与分期已还总金额是否一致
     * 校验订单与分期未还总金额是否一致
     *
     * @param loan 借据对象
     * @param termList 还款计划集合
     * @param isReversed 是否为冲销场景
     */
    private void checkLoanAmt(LoanDO loan, List<TermDO> termList, boolean isReversed) {
        int schdPrinSum = termList.stream().mapToInt(TermDO::getSchdTotalPrin).sum();
        // 冲销场景跳过放款本金校验
        if (!isReversed) {
            ExceptionUtils.checkArgument(schdPrinSum == null2Zero(loan.getLoanPrin()), ErrorResponseEnum.LOAN_CHECK_ERROR,
                    String.format("%s订单分期本金不平衡,订单：%s，分期；%s", loan.getBillNo(), loan.getLoanPrin(), schdPrinSum));
        }
        int schdAmtSum = termList.stream().mapToInt(TermDO::getSchdTotalAmt).sum();
        ExceptionUtils.checkArgument(schdAmtSum == null2Zero(loan.getSchdTotalAmt()), ErrorResponseEnum.LOAN_CHECK_ERROR,
                String.format("%s订单分期应还总金额不平衡,订单：%s，分期；%s", loan.getBillNo(), loan.getSchdTotalAmt(), schdAmtSum));
        int paidAmtSum = termList.stream().mapToInt(TermDO::getPaidAmt).sum();
        ExceptionUtils.checkArgument(paidAmtSum == null2Zero(loan.getPaidAmt()), ErrorResponseEnum.LOAN_CHECK_ERROR,
                String.format("%s订单分期已还总金额不平衡,订单：%s，分期；%s", loan.getBillNo(), loan.getPaidAmt(), paidAmtSum));
        int unpaidAmtSum = termList.stream().mapToInt(TermDO::getUnpaidAmt).sum();
        ExceptionUtils.checkArgument(unpaidAmtSum == null2Zero(loan.getUnpaidAmt()), ErrorResponseEnum.LOAN_CHECK_ERROR,
                String.format("%s订单分期未还总金额不平衡,订单：%s，分期；%s", loan.getBillNo(), loan.getUnpaidAmt(), unpaidAmtSum));
    }

    /**
     * 检查实际应还金额是否为负值
     * 校验应还金额是否平衡
     * 本息保: 实际应还 = 已还 + 未还
     */
    private void checkSchdAmt(TermDO term) {
        ExceptionUtils.checkArgument(notLessThanZero(term.getSchdPrin())
                || notLessThanZero(term.getSchdInt())
                || notLessThanZero(term.getSchdGuaranteeFee())
                || notLessThanZero(term.getSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "实际应还为负值:" + term.getTermId());
        int schdAmtSum = sum(term.getSchdPrin(), term.getSchdInt(), term.getSchdGuaranteeFee());
        ExceptionUtils.checkArgument(schdAmtSum == null2Zero(term.getSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "实际应还金额不平衡:" + term.getTermId());
    }

    public void checkLoanBO(LoanBO loan, List<TermBO> termList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        ExceptionUtils.checkArgumentWithExtraMsg(loan.getLoanTerm() == termList.size(), ErrorResponseEnum.Loan_TERM_COUNT_CHECK_ERROR,
                loan.getBillNo() + "," + termList.size());
        // 校验还款计划金额
        termList.forEach(this::checkTermAmt);
        // 校验还款日
        Map<Integer, LocalDate> termDueDates = termList.stream().collect(Collectors.toMap(TermBO::getTermNo, TermBO::getPmtDueDate));
        checkDueDate(loan.getWithdrawDate(), termDueDates);
        // 费率校验
        checkRate(loan, termList);
    }

    public void checkTermBOList(List<TermBO> termList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        // 校验还款计划金额
        termList.forEach(this::checkTermAmt);
    }

    private void checkRate(LoanBO loan, List<TermBO> termList) {
        List<Integer> integers = termList.stream()
                .sorted(Comparator.comparingInt(TermBO::getTermNo))
                .map(termBO -> TermComponentType.getTermSumComponent().stream()
                        .mapToInt(componentType -> LoanAmtReflectionUtil.getTermIntAmt(termBO, componentType, ComponentAmountType.SCHD)).sum()).collect(Collectors.toList());
        BigDecimal realRate = FeeFunctionUtils.calcIRR(loan.getWithdrawAmt(), integers);
        // TODO 账期制产品按此算法有可能会超36
        if (FeeFunctionUtils.overUpperLimit(realRate)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_OVER_UPPER_LIMIT, loan.getUid() + ":" + realRate);
        }
    }

    public void checkTermAmtList(List<TermDO> clsTermList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(clsTermList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        // 校验还款计划金额
        clsTermList.forEach(this::checkTermAmt);

    }

    /**
     * 校验联合贷子订单的还款计划
     *
     * @param termList      分期列表
     * @param subLoanTrials 子借据试算
     */
    public void checkJointTrialTermList(List<TermTrial> termList, List<JointSubLoanTrial> subLoanTrials) {
        Map<Integer, List<JointSubTermTrial>> termMap = subLoanTrials.stream()
                .flatMap(jointSubLoanTrial -> jointSubLoanTrial.getJointSubTermTrials().stream())
                .collect(Collectors.toList())
                .stream().collect(Collectors.groupingBy(JointSubTermTrial::getTermNo));
        termList.forEach(termTrial -> {
            List<JointSubTermTrial> jointSubTermTrials = termMap.get(termTrial.getTermNo());
            ExceptionUtils.checkNotEmpty(jointSubTermTrials, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("联合贷子订单分期信息不能为空,termNo:%s", termTrial.getTermNo()));
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getOriginalPrincipal()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getOriginalPrincipal).sum(), "联合贷原始本金不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getOriginalInterest()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getOriginalInterest).sum(), "联合贷原始利息不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getOriginalGuaranteeFee()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getOriginalGuaranteeFee).sum(), "联合贷原始保费不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getOriginalTotalAmount()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getOriginalTotalAmount).sum(), "联合贷原始总金额不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getPrincipal()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getPrincipal).sum(), "联合贷应还本金不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getInterest()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getInterest).sum(), "联合贷应还利息不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getGuaranteeFee()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getGuaranteeFee).sum(), "联合贷应还保费不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getTotalAmount()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getTotalAmount).sum(), "联合贷应还总金额不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getAdjustPrincipal()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getAdjustPrincipal).sum(), "联合贷调整本金不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getAdjustInterest()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getAdjustInterest).sum(), "联合贷调整利息不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getAdjustGuaranteeFee()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getAdjustGuaranteeFee).sum(), "联合贷调整保费不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getCouponInterest()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getCouponInterest).sum(), "联合贷优惠利息不一致");
            ExceptionUtils.checkArgument(IntegerUtil.null2Zero(termTrial.getCouponGuaranteeFee()) == jointSubTermTrials.stream().mapToInt(JointSubTermTrial::getCouponGuaranteeFee).sum(), "联合贷优惠保费不一致");
        });
    }

    /**
     * 校验联合贷还款计划
     *
     * @param termList 分期列表
     * @param termMap  子订单分期列表
     */
    public void checkJointTermList(List<TermDO> termList, Map<Integer, List<SubTermDO>> termMap) {
        termList.forEach(term -> {
            List<SubTermDO> subTermList = termMap.get(term.getTermNo());
            checkJointTerm(term, subTermList);
        });

    }

    /**
     * 校验联合贷子订单还款计划
     *
     * @param term        分期
     * @param subTermList 子分期列表
     */
    private void checkJointTerm(TermDO term, List<SubTermDO> subTermList) {
        TermComponentType.getTermSumComponent().forEach(componentType -> Arrays.stream(ComponentAmountType.values()).forEach(amountType -> {
            int subSumAmt = subTermList.stream().mapToInt(subTerm -> LoanAmtReflectionUtil.getTermIntAmt(subTerm, componentType, amountType)).sum();
            int mainAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, amountType);
            ExceptionUtils.checkArgument(subSumAmt == mainAmt, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                    String.format("联合贷子分期金额异常,termId:%s，%s,%s", term.getTermId(), componentType, amountType));
        }));
    }
}

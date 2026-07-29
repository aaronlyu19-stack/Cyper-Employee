package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.LogMonitorKeyEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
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
 * 资金订单校验管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/25
 */
@Component
public class LoanFundCheckManager {

    @Autowired
    private LogMonitorService logMonitorService;


    /**
     * 不允许出现负值的金额类型列表
     */
    private static final List<ComponentAmountType> NOT_NEGATIVE_AMT_TYPE_LIST = Lists.newArrayList(
            ComponentAmountType.ORIG
            , ComponentAmountType.SCHD
            , ComponentAmountType.UNPAID
            , ComponentAmountType.SCHD_ACL
            , ComponentAmountType.PAID
    );

    /**
     * 借据与还款计划校验
     *
     * @param loanFund        资金借据对象
     * @param allTermFundList 资金还款计划集合 必须包含订单下全部集合
     */
    public void checkLoanFund(LoanFundDO loanFund, List<TermFundDO> allTermFundList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(allTermFundList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        ExceptionUtils.checkArgumentWithExtraMsg(loanFund.getLoanTerm() == allTermFundList.size(), ErrorResponseEnum.Loan_TERM_COUNT_CHECK_ERROR,
                loanFund.getBillNo() + "," + allTermFundList.size());
        // 校验还款计划金额
        checkTermFundAmtList(allTermFundList);
        // 校验还款日
        checkDueDate(loanFund, allTermFundList);
        // 校验订单和分期金额数据平衡
        this.checkLoanFundAmt(loanFund, allTermFundList);
        // 费率校验
        checkRate(loanFund, allTermFundList);
    }

    private void checkRate(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        BigDecimal realRate = FeeFunctionUtils.calcIRR(loanFund.getLoanPrin(), termFundList.stream().map(TermFundDO::getSchdTotalAmt).collect(Collectors.toList()));
        if (FeeFunctionUtils.overUpperLimit(realRate)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_OVER_UPPER_LIMIT,
                    String.format("%s,%s借款分期反算年化超36,「 realAnnualFeeRateL:%s 」", loanFund.getBillNo(), loanFund.getProductCd(), realRate), loanFund);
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

    private void checkDueDate(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        termFundList.sort(Comparator.comparing(TermFundDO::getTermNo));
        Map<Integer, LocalDate> termDueDates = termFundList.stream().collect(Collectors.toMap(TermFundDO::getTermNo, TermFundDO::getPmtDueDate));
        checkDueDate(loanFund.getWithdrawDate(), termDueDates);
    }

    /**
     * 还款计划校验
     */
    private void checkTermFundAmt(TermFundDO termFund) {
        // 负数校验
        this.negativeCheck(termFund, termFund.getTermId());
        // 成分自平衡校验
        this.checkOrigAmt(termFund, termFund.getTermId());
        // 汇总金额校验： AMOUNT = 各成分金额之和
        checkSumAmt(termFund);
    }

    private void checkSumAmt(TermFundDO termFund) {
        // AMOUNT值公式自平衡校验
        // 校验原始金额
        int origAmtSum = sum(termFund.getSchdTotalAmt(), termFund.getAdjAmt());
        ExceptionUtils.checkArgument(origAmtSum == null2Zero(termFund.getOrigSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s原始应还金额公式自平衡校验异常,amt:%s,计算:%s", termFund.getTermId(), termFund.getOrigSchdAmt(), origAmtSum));
        // 校验应还总金额
        int schdTotalAmtSum = sum(termFund.getUnpaidAmt(), termFund.getPaidAmt());
        ExceptionUtils.checkArgument(schdTotalAmtSum == null2Zero(termFund.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s应还金额公式自平衡校验异常,amt:%s,计算:%s", termFund.getTermId(), termFund.getSchdTotalAmt(), schdTotalAmtSum));
        // 汇总校验
        // 校验原始总金额
        int origAmt = getSumAmt(termFund, ComponentAmountType.ORIG);
        ExceptionUtils.checkArgument(origAmt == null2Zero(termFund.getOrigSchdAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s原始应还金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getOrigSchdAmt(), origAmt));
        // 校验应还总金额
        int schdAmtSum = getSumAmt(termFund, ComponentAmountType.SCHD);
        ExceptionUtils.checkArgument(schdAmtSum == null2Zero(termFund.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s应还金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getSchdTotalAmt(), schdAmtSum));
        // 校验未还金额
        int unpaidAmtSum = getSumAmt(termFund, ComponentAmountType.UNPAID);
        ExceptionUtils.checkArgument(unpaidAmtSum == null2Zero(termFund.getUnpaidAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s未还总金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getUnpaidAmt(), unpaidAmtSum));
        // 校验调整金额
        int adjAmtSum = getSumAmt(termFund, ComponentAmountType.ADJUST);
        ExceptionUtils.checkArgument(adjAmtSum == null2Zero(termFund.getAdjAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s调整金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getAdjAmt(), adjAmtSum));
        // 校验应结金额
        int schdActualAmtSum = getSumAmt(termFund, ComponentAmountType.SCHD_ACL);
        ExceptionUtils.checkArgument(schdActualAmtSum == null2Zero(termFund.getSchdActualAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s应结总金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getSchdActualAmt(), schdActualAmtSum));
        // 校验实结金额
        int actualAmtSum = getSumAmt(termFund, ComponentAmountType.PAID);
        ExceptionUtils.checkArgument(actualAmtSum == null2Zero(termFund.getPaidAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR,
                String.format("%s实结总金额不平衡,amt:%s,计算:%s", termFund.getTermId(), termFund.getPaidAmt(), actualAmtSum));

        // 校验应还金额
        this.checkSchdAmt(termFund);
    }

    /**
     * 计算各成分汇总金额
     *
     * @param termFund   金额对象
     * @param amountType 金额类型
     * @return 各成分汇总金额
     */
    private static int getSumAmt(TermFundDO termFund, ComponentAmountType amountType) {
        return TermComponentType.getTermSumComponent().stream().mapToInt(termComponentType -> LoanAmtReflectionUtil.getTermIntAmt(termFund, termComponentType, amountType)).sum();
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
     * 原始值: 原始 = 应还 + 调账
     * 应还值: 应还 = 已结 + 未还
     */
    private void checkOrigAmt(Object term, String termId) {
        TermComponentType.getTermSumComponent().forEach(componentType -> {
            int origAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.ORIG);
            int schdAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.SCHD);
            int adjAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.ADJUST);
            int unpaidAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.UNPAID);
            int actualAmt = LoanAmtReflectionUtil.getTermIntAmt(term, componentType, ComponentAmountType.PAID);

            int sumOrig = sum(schdAmt, adjAmt);
            // 原始 = 应还 + 调整 + 优惠
            ExceptionUtils.checkArgument(origAmt == sumOrig, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("%s原始金额公式计算不平衡:%s,实际：%s，计算：%s", termId, componentType, origAmt, sumOrig));
            int sumSchd = sum(unpaidAmt, actualAmt);
            // 应还 = 已结 + 未还
            ExceptionUtils.checkArgument(schdAmt == sumSchd, ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, String.format("%s应还金额公式计算不平衡:%s,实际：%s，计算：%s", termId, componentType, schdAmt, sumSchd));
        });
    }

    /**
     * 校验订单放款本金与分期总本金是否一致
     */
    private void checkLoanFundAmt(LoanFundDO loanFund, List<TermFundDO> termFundList) {
        int schdPrinSum = termFundList.stream().mapToInt(TermFundDO::getSchdTotalPrin).sum();
        ExceptionUtils.checkArgument(schdPrinSum == null2Zero(loanFund.getLoanPrin()), ErrorResponseEnum.LOAN_CHECK_ERROR,
                String.format("%s订单分期本金不平衡,订单：%s，分期；%s", loanFund.getBillNo(), loanFund.getLoanPrin(), schdPrinSum));
    }

    /**
     * 检查实际应还金额是否为负值
     * 校验应还金额是否平衡
     * 本息保: 实际应还 = 已还 + 未还
     */
    private void checkSchdAmt(TermFundDO termFund) {
        ExceptionUtils.checkArgument(notLessThanZero(termFund.getSchdTotalPrin())
                || notLessThanZero(termFund.getSchdTotalInt())
                || notLessThanZero(termFund.getSchdTotalPen())
                || notLessThanZero(termFund.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "实际应还为负值:" + termFund.getTermId());
        int schdAmtSum = sum(termFund.getSchdTotalPrin(), termFund.getSchdTotalInt(), termFund.getSchdTotalPen());
        ExceptionUtils.checkArgument(schdAmtSum == null2Zero(termFund.getSchdTotalAmt()), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "实际应还金额不平衡:" + termFund.getTermId());
    }


    /**
     * 校验还款计划金额
     * @param clsTermFundList 待校验列表
     */
    public void checkTermFundAmtList(List<TermFundDO> clsTermFundList) {
        // 还款计划列表校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(clsTermFundList), ErrorResponseEnum.LOAN_TERM_CHECK_ERROR, "还款计划不能为空");
        // 校验还款计划金额
        clsTermFundList.forEach(this::checkTermFundAmt);

    }
}

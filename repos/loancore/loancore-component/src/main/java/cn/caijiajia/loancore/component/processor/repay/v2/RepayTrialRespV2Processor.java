package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.bo.repay.SubRepayBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContextV2;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款试算响应
 * 将入账结果转换为试算结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class RepayTrialRespV2Processor extends BaseRepayProcessor<RepayTrialContextV2> {

    @Override
    protected ExecuteStatus doProcess(RepayTrialContextV2 context) {
        RepayBO repayBO = context.getRepayBO();
        SubRepayBO subRepayBO = context.getSubRepayBO();

        // 转换入账结果
        final List<RepayTrialLoan> repayTrialLoanList = repayBO.getRepayLoanList().stream()
                .map(repayLoanBO -> {
                    LoanBO loanBO = context.getLoanMap().get(repayLoanBO.getBillNo());
                    List<TermBO> termBOS = context.getTermMap().get(repayLoanBO.getBillNo());
                    RepayTrialLoan repayTrialLoan = transferRepayTrialLoan(loanBO, termBOS, context.getRepayIncomeResult(),
                            repayLoanBO, repayBO.getUid());
                    // 补充子借据结果
                    if (repayTrialLoan != null && MapUtils.isNotEmpty(subRepayBO.getSubRepayIncomeResult())) {
                        List<SubRepayTrialLoan> subRepayTrialLoanList = transferSubRepayTrials(subRepayBO.getSubLoanMap(), subRepayBO.getSubTermMap(), subRepayBO.getSubRepayIncomeResult(), repayLoanBO);
                        repayTrialLoan.setSubRepayTrialLoanList(subRepayTrialLoanList);
                    }
                    return repayTrialLoan;
                }).filter(Objects::nonNull)
                .collect(Collectors.toList());

        final Integer totalRepayAmount = repayTrialLoanList.stream().mapToInt(repayTrialLoan -> IntegerUtil.null2Zero(repayTrialLoan.getRepayAmount())).sum();
        final RepayTrialResp repayTrialResp = BaseResp.newSuccessResp(new RepayTrialResp()).setRepayAmount(totalRepayAmount).setRepayTrialLoanList(repayTrialLoanList);
        context.setResult(repayTrialResp);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * @param termMap
     * @param repayIncomeResult
     * @param repayLoanBO
     * @param uid
     * @return
     */
    private RepayTrialLoan transferRepayTrialLoan(LoanBO loanBO, List<TermBO> termBOS, Map<String, List<LoanChangeBO>> repayIncomeResult,
                                                  RepayLoanBO repayLoanBO, String uid) {
        // 按订单号转换入账明细
        final Map<String, LoanChangeBO> loanRepayIncomeResultMap = repayIncomeResult.values().stream().flatMap(List::stream).collect(Collectors.toMap(LoanChangeBO::getBillNo, v -> v));
        if (!loanRepayIncomeResultMap.containsKey(repayLoanBO.getBillNo())) {
            return null;
        }

        LoanChangeBO loanChangeBO = loanRepayIncomeResultMap.get(repayLoanBO.getBillNo());
        // 订单试算明细
        RepayTrialLoan repayTrialLoan = new RepayTrialLoan();
        repayTrialLoan.setUid(uid);
        repayTrialLoan.setJointLoan(Indicator.valueFrom(loanBO.getIsJointLoan()));
        repayTrialLoan.setBillNo(loanChangeBO.getBillNo());
        // 分期试算明细
        final List<RepayTrialTerm> repayTrialTermList = transferRepayTrialTerm(repayLoanBO.getRepayTermList(), loanChangeBO.getTermChangeBOS(), termBOS);

        repayTrialLoan.setRepayTrialTermList(repayTrialTermList);
        // 订单层还款金额
        repayTrialTermList.forEach(repayTrialTerm -> RepayMapper.INSTANCE.fillLoanRepayAmount(repayTrialLoan, repayTrialTerm));

        return repayTrialLoan;
    }

    private List<SubRepayTrialLoan> transferSubRepayTrials(Map<String, LoanBO> subLoanMap, Map<String, List<TermBO>> subTermMap, Map<String, List<LoanChangeBO>> subRepayIncomeResult, RepayLoanBO repayLoanBO) {
        final Map<String, List<LoanChangeBO>> subLoanRepayIncomeResultMap = subRepayIncomeResult.values().stream()
                .flatMap(List::stream).collect(Collectors.groupingBy(LoanChangeBO::getMainBillNo));
        if (MapUtils.isEmpty(subLoanRepayIncomeResultMap) || !subLoanRepayIncomeResultMap.containsKey(repayLoanBO.getBillNo())) {
            return null;
        }
        List<LoanChangeBO> subLoanChangeBOList = subLoanRepayIncomeResultMap.get(repayLoanBO.getBillNo());
        return transferSubRepayTrialLoan(subLoanMap, subTermMap, repayLoanBO.getRepayTermList(), subLoanChangeBOList);
    }

    private List<SubRepayTrialLoan> transferSubRepayTrialLoan(Map<String, LoanBO> subLoanMap, Map<String, List<TermBO>> subTermMap, List<RepayTermBO> repayTermList, List<LoanChangeBO> subLoanChangeBOList) {
        return subLoanChangeBOList.stream().map(subLoanChangeBO -> {
            LoanBO subLoanBO = subLoanMap.get(subLoanChangeBO.getBillNo());
            // 订单试算明细
            SubRepayTrialLoan repayTrialLoan = new SubRepayTrialLoan();
            repayTrialLoan.setSubBillNo(subLoanChangeBO.getBillNo());
            repayTrialLoan.setSubAssetId(subLoanBO.getAssetId());
            // 分期试算明细
            final List<RepayTrialTerm> repayTrialTermList = transferRepayTrialTerm(repayTermList, subLoanChangeBO.getTermChangeBOS(), subTermMap.get(subLoanChangeBO.getBillNo()));
            repayTrialLoan.setRepayTrialTermList(repayTrialTermList);
            // 订单层还款金额
            repayTrialTermList.forEach(repayTrialTerm -> RepayMapper.INSTANCE.fillLoanRepayAmount(repayTrialLoan, repayTrialTerm));
            return repayTrialLoan;
        }).collect(Collectors.toList());
    }

    private List<RepayTrialTerm> transferRepayTrialTerm(List<RepayTermBO> repayTermList, List<TermChangeBO> termChangeBOS, List<TermBO> termBOS) {
        Map<String, TermBO> termBOMap = termBOS.stream().collect(Collectors.toMap(TermBO::getTermId, v -> v));
        // 按分期号转换入账明细
        final Map<Integer, TermChangeBO> termRepayIncomeResultMap = termChangeBOS.stream().collect(Collectors.toMap(TermChangeBO::getTermNo, v -> v));
        return repayTermList.stream().map(repayTermBO -> {
            final TermChangeBO termChangeBO = termRepayIncomeResultMap.get(repayTermBO.getTermNo());
            TermBO termBO = termBOMap.get(termChangeBO.getTermId());
            RepayTrialTerm repayTrialTerm = new RepayTrialTerm();
            repayTrialTerm.setTermId(termChangeBO.getTermId());
            repayTrialTerm.setTermNo(termChangeBO.getTermNo());
            repayTrialTerm.setRepaymentDate(DateUtil.toDate(termBO.getPmtDueDate()));
            repayTrialTerm.setRepayScene(repayTermBO.getRepaySceneEnum().name());
            // 分期层还款金额
            fillTermRepayAmount(repayTrialTerm, termChangeBO);
            return repayTrialTerm;
        }).collect(Collectors.toList());
    }

    /**
     * 填充分期还款金额
     * 1. 还款金额等于还款成分的变动金额之和
     * 2. 提前结清减免金额等于提前结清应还成分的变动金额之和
     *
     * @param repayTrialTerm
     * @param termChangeBO
     */
    private static void fillTermRepayAmount(RepayTrialTerm repayTrialTerm, TermChangeBO termChangeBO) {
        termChangeBO.getTermComponentChangeBOS()
                .forEach(termComponentChangeBO -> {
                    final int postAmount = termComponentChangeBO.getAmountBO().getPostVal();
                    if (ComponentAmountType.PAID.equals(termComponentChangeBO.getComponentAmountType())) {
                        buildRepayAmt(repayTrialTerm, termComponentChangeBO, postAmount);
                    }
                    if (ComponentAmountType.SCHD.equals(termComponentChangeBO.getComponentAmountType())) {
                        buildSchdAmt(repayTrialTerm, termComponentChangeBO, postAmount);
                    }
                });
    }

    private static void buildRepayAmt(RepayTrialTerm repayTrialTerm, TermComponentChangeBO termComponentChangeBO, int postAmount) {
        if (TermComponentType.PRINCIPAL.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayPrincipal(IntegerUtil.sum(repayTrialTerm.getRepayPrincipal(), postAmount));
        }
        if (TermComponentType.INTEREST.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayInterest(IntegerUtil.sum(repayTrialTerm.getRepayInterest(), postAmount));
        }
        if (TermComponentType.GUARANTEE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayGuaranteeFee(IntegerUtil.sum(repayTrialTerm.getRepayGuaranteeFee(), postAmount));
        }
        if (TermComponentType.PENALTY.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayPen(IntegerUtil.sum(repayTrialTerm.getRepayPen(), postAmount));
        }
        if (TermComponentType.COMPOUND.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayCompFee(IntegerUtil.sum(repayTrialTerm.getRepayCompFee(), postAmount));
        }
        if (TermComponentType.LATE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayLateFee(IntegerUtil.sum(repayTrialTerm.getRepayLateFee(), postAmount));
        }
        if (TermComponentType.ADV_SETTLE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setRepayPreFee(IntegerUtil.sum(repayTrialTerm.getRepayPreFee(), postAmount));
        }
        repayTrialTerm.setRepayAmount(IntegerUtil.sum(repayTrialTerm.getRepayAmount(), postAmount));
    }

    private static void buildSchdAmt(RepayTrialTerm repayTrialTerm, TermComponentChangeBO termComponentChangeBO, int postAmount) {
        if (TermComponentType.PRINCIPAL.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledPrincipal(IntegerUtil.sum(repayTrialTerm.getScheduledPrincipal(), postAmount));
        }
        if (TermComponentType.INTEREST.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledInterest(IntegerUtil.sum(repayTrialTerm.getScheduledInterest(), postAmount));
        }
        if (TermComponentType.GUARANTEE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledGuaranteeFee(IntegerUtil.sum(repayTrialTerm.getScheduledGuaranteeFee(), postAmount));
        }
        if (TermComponentType.PENALTY.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledPen(IntegerUtil.sum(repayTrialTerm.getScheduledPen(), postAmount));
        }
        if (TermComponentType.COMPOUND.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledCompFee(IntegerUtil.sum(repayTrialTerm.getScheduledCompFee(), postAmount));
        }
        if (TermComponentType.LATE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledLateFee(IntegerUtil.sum(repayTrialTerm.getScheduledLateFee(), postAmount));
        }
        if (TermComponentType.ADV_SETTLE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
            repayTrialTerm.setScheduledPreFee(IntegerUtil.sum(repayTrialTerm.getScheduledPreFee(), postAmount));
        }
        repayTrialTerm.setScheduledAmount(IntegerUtil.sum(repayTrialTerm.getScheduledAmount(), postAmount));
    }
}

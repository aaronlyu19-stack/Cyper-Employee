package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.RepayTrialLoan;
import cn.caijiajia.loancore.common.resp.RepayTrialResp;
import cn.caijiajia.loancore.common.resp.RepayTrialTerm;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.repay.context.RepayTrialContext;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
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
public class RepayTrialRespProcessor extends BaseRepayProcessor<RepayTrialContext> {

    @Override
    protected ExecuteStatus doProcess(RepayTrialContext context) {
        final RepayBO repayBO = context.getRepayBO();
        final Map<String, LoanBO> loanMap = context.getLoanMap();
        final Map<String, List<TermBO>> currentTermMap = context.getCurrentTermMap();
        final Map<String, List<LoanChangeBO>> repayIncomeResult = ObjectUtil.getWithoutNull(context.getRepayIncomeResult(), "还款试算结果不能为空");
        // 按订单号转换入账明细 FIXME 不能直接groupBy后直接转map
        final Map<String, List<LoanChangeBO>> loanRepayIncomeResultMap = repayIncomeResult.values().stream().flatMap(List::stream).collect(Collectors.groupingBy(LoanChangeBO::getBillNo));

        final List<RepayLoanBO> repayLoanList = repayBO.getRepayLoanList();
        final List<RepayTrialLoan> repayTrialLoanList = repayLoanList.stream().map(repayLoanBO -> {
            final String billNo = repayLoanBO.getBillNo();
            final List<TermBO> termBOList = currentTermMap.get(billNo);
            final LoanBO loanBO = loanMap.get(billNo);
            final List<LoanChangeBO> loanChangeBOList = loanRepayIncomeResultMap.get(billNo);
            // 按分期号转换入账明细
            final Map<String, List<TermChangeBO>> termRepayIncomeResultMap = loanChangeBOList.stream().map(LoanChangeBO::getTermChangeBOS).flatMap(List::stream).collect(Collectors.groupingBy(TermChangeBO::getTermId));
            // 订单试算明细
            RepayTrialLoan repayTrialLoan = new RepayTrialLoan();
            repayTrialLoan.setUid(loanBO.getUid());
            repayTrialLoan.setBillNo(billNo);

            // 分期试算明细
            final List<RepayTermBO> repayTermList = repayLoanBO.getRepayTermList();
            final Map<String, TermBO> termIdMap = ClsCollectionUtil.toMap(termBOList, TermBO::getTermId);
            final List<RepayTrialTerm> repayTrialTermList = repayTermList.stream().map(repayTermBO -> {
                RepayTrialTerm repayTrialTerm = new RepayTrialTerm();
                final TermBO termBO = termIdMap.get(repayTermBO.getTermId());
                repayTrialTerm.setTermId(termBO.getTermId());
                repayTrialTerm.setTermNo(termBO.getTermNo());
                repayTrialTerm.setRepaymentDate(DateUtil.toDate(termBO.getPmtDueDate()));
                repayTrialTerm.setRepayScene(repayTermBO.getRepaySceneEnum().name());
                // 分期层应还金额
                RepayMapper.INSTANCE.fillTermScheduledAmount(repayTrialTerm, termBO);
                final List<TermChangeBO> termChangeBOList = termRepayIncomeResultMap.get(repayTermBO.getTermId());
                // 分期层还款金额
                this.fillTermRepayAmount(repayTrialTerm, termChangeBOList);
                return repayTrialTerm;
            }).collect(Collectors.toList());
            repayTrialLoan.setRepayTrialTermList(repayTrialTermList);
            // 订单层还款金额
            repayTrialTermList.forEach(repayTrialTerm -> RepayMapper.INSTANCE.fillLoanRepayAmount(repayTrialLoan, repayTrialTerm));
            return repayTrialLoan;
        }).collect(Collectors.toList());

        final Integer totalRepayAmount = repayTrialLoanList.stream().map(RepayTrialLoan::getRepayAmount).reduce(Integer::sum).orElse(IntegerUtil.ZERO);
        final RepayTrialResp repayTrialResp = BaseResp.newSuccessResp(new RepayTrialResp()).setRepayAmount(totalRepayAmount).setRepayTrialLoanList(repayTrialLoanList);
        context.setResult(repayTrialResp);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 填充分期还款金额
     * 1. 还款金额等于还款成分的变动金额之和
     * 2. 提前结清减免金额等于提前结清应还成分的变动金额之和
     *
     * @param repayTrialTerm
     * @param termChangeBOList
     */
    private void fillTermRepayAmount(RepayTrialTerm repayTrialTerm, List<TermChangeBO> termChangeBOList) {
        termChangeBOList.forEach(termChangeBO -> termChangeBO.getTermComponentChangeBOS()
                .forEach(termComponentChangeBO -> {
                    final int changeAmount = IntegerUtil.minus(termComponentChangeBO.getAmountBO().getPostVal(), termComponentChangeBO.getAmountBO().getPreVal());
                    if (ComponentAmountType.PAID.equals(termComponentChangeBO.getComponentAmountType())) {
                        if (TermComponentType.PRINCIPAL.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayPrincipal(IntegerUtil.sum(repayTrialTerm.getRepayPrincipal(), changeAmount));
                        }
                        if (TermComponentType.INTEREST.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayInterest(IntegerUtil.sum(repayTrialTerm.getRepayInterest(), changeAmount));
                        }
                        if (TermComponentType.GUARANTEE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayGuaranteeFee(IntegerUtil.sum(repayTrialTerm.getRepayGuaranteeFee(), changeAmount));
                        }
                        if (TermComponentType.PENALTY.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayPen(IntegerUtil.sum(repayTrialTerm.getRepayPen(), changeAmount));
                        }
                        if (TermComponentType.COMPOUND.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayCompFee(IntegerUtil.sum(repayTrialTerm.getRepayCompFee(), changeAmount));
                        }
                        if (TermComponentType.LATE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayLateFee(IntegerUtil.sum(repayTrialTerm.getRepayLateFee(), changeAmount));
                        }
                        if (TermComponentType.ADV_SETTLE_FEE.equals(termComponentChangeBO.getTermComponentType())) {
                            repayTrialTerm.setRepayPreFee(IntegerUtil.sum(repayTrialTerm.getRepayPreFee(), changeAmount));
                        }
                        repayTrialTerm.setRepayAmount(IntegerUtil.sum(repayTrialTerm.getRepayAmount(), changeAmount));
                    }
                }));
    }
}

package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.resp.LoanTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendTrialContext;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/9 5:16 PM
 */
@Component
public class JointLendTrialRespProcessor extends BaseLendProcessor<JointLendTrialContext> {

    @Override
    protected ExecuteStatus doProcess(JointLendTrialContext context) {
        LoanBO loanBO = context.getLoan();
        List<TermTrial> termList = context.getMainTermList();

        int totalPrincipal = termList.stream().mapToInt(term -> IntegerUtil.null2Zero(term.getPrincipal())).sum();
        int totalInterest = termList.stream().mapToInt(term -> IntegerUtil.null2Zero(term.getInterest())).sum();
        int totalGuaranteeFee = termList.stream().mapToInt(term -> IntegerUtil.null2Zero(term.getGuaranteeFee())).sum();
        int totalAdjAmt = termList.stream().mapToInt(term -> IntegerUtil.sum(
                IntegerUtil.null2Zero(term.getAdjustPrincipal()), IntegerUtil.null2Zero(term.getAdjustInterest()),
                IntegerUtil.null2Zero(term.getAdjustGuaranteeFee()))).sum();
        int couponAmt = termList.stream().mapToInt(term -> IntegerUtil.sum(IntegerUtil.null2Zero(term.getCouponInterest()),
                IntegerUtil.null2Zero(term.getCouponGuaranteeFee()))).sum();
        // 构建试算订单
        LoanTrial loan = new LoanTrial()
                .setInterestRate(loanBO.getInterestRate())
                .setAprIntRate(FeeFunctionUtils.irrToAPR(loanBO.getInterestRate(), loanBO.getLoanTerm()).setScale(4, RoundingMode.HALF_UP))
                .setTotalAmt(IntegerUtil.sum(totalPrincipal, totalInterest, totalGuaranteeFee))
                .setTotalPrincipal(totalPrincipal)
                .setTotalInterest(totalInterest)
                .setTotalGuaranteeFee(totalGuaranteeFee)
                .setTotalCouponAmt(couponAmt)
                .setTotalAdjAmt(totalAdjAmt)
                .setTermList(termList);

        loan.setJointSubLoanTrialList(context.getSubLoanTrials());
        final LendTrialResp lendTrialResp = BaseResp.newSuccessResp(new LendTrialResp())
                .setLoan(loan);
        context.setResult(lendTrialResp);

        return ExecuteStatus.STOP;
    }
}

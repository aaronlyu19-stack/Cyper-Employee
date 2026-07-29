package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.resp.LoanTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.util.FeeFunctionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.List;

/**
 * <pre>
 * 返回借据状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendTrialRespProcessor extends BaseLendProcessor<LendTrialContext> {

    @Autowired
    private LoanCheckManager checkManager;

    @Override
    protected ExecuteStatus doProcess(LendTrialContext context) {
        final LoanBO loanBO = context.getLoan();
        final List<TermWihBigDecimalBO> currentTermList = ObjectUtil.getWithoutNull(context.getCurrentTermList(), ErrorResponseEnum.LEND_TRIAL_TERM_NULL);
        final List<TermBO> termList = LoanAmtReflectionUtil.termBOFormat(loanBO.getWithdrawAmt(), currentTermList);
        checkManager.checkLoanBO(loanBO, termList);

        int totalPrincipal = IntegerUtil.ZERO;
        int totalInterest = IntegerUtil.ZERO;
        int totalGuaranteeFee = IntegerUtil.ZERO;
        int totalAdjAmt = IntegerUtil.ZERO;
        int couponAmt = IntegerUtil.ZERO;
        List<TermTrial> termTrialList = Lists.newArrayList();
        for (TermBO term : termList) {
            totalPrincipal = IntegerUtil.plus(totalPrincipal, IntegerUtil.null2Zero(term.getPrincipal()));
            totalInterest = IntegerUtil.plus(totalInterest, IntegerUtil.null2Zero(term.getInterest()));
            totalGuaranteeFee = IntegerUtil.plus(totalGuaranteeFee, IntegerUtil.null2Zero(term.getGuaranteeFee()));
            totalAdjAmt = IntegerUtil.sum(totalAdjAmt, IntegerUtil.null2Zero(term.getAdjustPrincipal()), IntegerUtil.null2Zero(term.getAdjustInterest()),
                    IntegerUtil.null2Zero(term.getAdjustGuaranteeFee()));
            couponAmt = IntegerUtil.sum(couponAmt, IntegerUtil.null2Zero(term.getCouponInterest()), IntegerUtil.null2Zero(term.getCouponGuaranteeFee()));
            // 构建试算分期
            termTrialList.add(convertTermTrial(term));

        }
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
                .setTermList(termTrialList);
        final LendTrialResp lendTrialResp = BaseResp.newSuccessResp(new LendTrialResp())
                .setLoan(loan);
        context.setResult(lendTrialResp);
        return ExecuteStatus.STOP;
    }

    /**
     * 试算分期转换
     *
     * @param term 分期
     * @return 试算分期
     */
    public static TermTrial convertTermTrial(TermBO term) {
        return new TermTrial()
                .setTermNo(term.getTermNo())
                .setRepaymentDate(DateUtil.toDate(term.getPmtDueDate()))
                .setOriginalTotalAmount(IntegerUtil.sum(IntegerUtil.null2Zero(term.getOriginPrincipal()),
                        IntegerUtil.null2Zero(term.getOriginInterest()), IntegerUtil.null2Zero(term.getOriginGuaranteeFee())))
                .setOriginalPrincipal(IntegerUtil.null2Zero(term.getOriginPrincipal()))
                .setOriginalInterest(IntegerUtil.null2Zero(term.getOriginInterest()))
                .setOriginalGuaranteeFee(IntegerUtil.null2Zero(term.getOriginGuaranteeFee()))
                .setTotalAmount(IntegerUtil.sum(IntegerUtil.null2Zero(term.getPrincipal()),
                        IntegerUtil.null2Zero(term.getInterest()), IntegerUtil.null2Zero(term.getGuaranteeFee())))
                .setPrincipal(IntegerUtil.null2Zero(term.getPrincipal()))
                .setInterest(IntegerUtil.null2Zero(term.getInterest()))
                .setGuaranteeFee(IntegerUtil.null2Zero(term.getGuaranteeFee()))
                .setCouponInterest(IntegerUtil.null2Zero(term.getCouponInterest()))
                .setCouponGuaranteeFee(IntegerUtil.null2Zero(term.getCouponGuaranteeFee()))
                .setAdjustPrincipal(IntegerUtil.null2Zero(term.getAdjustPrincipal()))
                .setAdjustInterest(IntegerUtil.null2Zero(term.getAdjustInterest()))
                .setAdjustGuaranteeFee(IntegerUtil.null2Zero(term.getAdjustGuaranteeFee()));
    }

}

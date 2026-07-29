package cn.caijiajia.loancore.component.processor.adapter.repay;

import cn.caijiajia.loancore.common.type.EarlySettleAdvSettleFeeCalcType;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.context.EarlySettleContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.function.bo.RepayEarlySettleAdvSettleFee;
import cn.caijiajia.loancore.function.bo.RepayGuaranteeFee;
import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcAdvSettleFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.fee.repay.EarlySettleAdvFunction;
import cn.caijiajia.loancore.function.fee.repay.factory.EarlySettleFactory;
import cn.caijiajia.loancore.function.fee.repay.factory.IEarlySettleAdvSettleFeeCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class EarlySettleAdvFunctionAdapter {
    @Autowired
    private LendUtilService lendUtilService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    public List<RepayInterest> calculateInterest(EarlySettleContext context) {
        RepayOrderContext repayOrderContext = context.getRepayOrderContext();
        BigDecimal annualRate = lendUtilService.lendInterestAnnualRate(repayOrderContext.getLendConfig(), repayOrderContext.getLoanBO().getInterestRate());
        EarlySettleCalcInterest calcInterest = repayMapperProxy.buildEarlySettleCalcInterest(repayOrderContext, context.getTermWihBigDecimalBOS(), context.earlySettleInterestCalcType(), annualRate);
        return EarlySettleAdvFunction.calculateInterest(calcInterest);
    }

    public List<RepayGuaranteeFee> calculateGuaranteeFee(EarlySettleContext context) {
        RepayOrderContext repayOrderContext = context.getRepayOrderContext();
        BigDecimal annualRate = lendUtilService.lendInterestAnnualRate(repayOrderContext.getLendConfig(), repayOrderContext.getLoanBO().getInterestRate());
        EarlySettleCalcGuaranteeFee guaranteeFee = repayMapperProxy.buildEarlySettleCalcGuaranteeFee(repayOrderContext, context.getTermWihBigDecimalBOS(), context.earlySettleGuaranteeFeeCalcType(), annualRate);
        return EarlySettleAdvFunction.calculateGuaranteeFee(guaranteeFee);
    }

    public List<RepayEarlySettleAdvSettleFee> calculateAdvSettleFee(EarlySettleContext context,
                                                                    List<TermPrincipalInterest> bafflePrincipleInterest) {
        EarlySettleAdvSettleFeeCalcType earlySettleAdvSettleFeeCalcType = context.earlySettleAdvSettleFeeCalcType();
        EarlySettleCalcAdvSettleFee advSettleFee = buildEarlySettleCalcAdvSettleFee(context.getRepayOrderContext(),
                earlySettleAdvSettleFeeCalcType, bafflePrincipleInterest);
        IEarlySettleAdvSettleFeeCalculator advSettleFeeCalculator = EarlySettleFactory.getAdvSettleFeeCalculator(earlySettleAdvSettleFeeCalcType);
        return advSettleFeeCalculator.calculate(advSettleFee);
    }

    private EarlySettleCalcAdvSettleFee buildEarlySettleCalcAdvSettleFee(RepayOrderContext orderContext,
                                                                         EarlySettleAdvSettleFeeCalcType earlySettleAdvSettleFeeCalcType,
                                                                         List<TermPrincipalInterest> bafflePrincipleInterest) {
        EarlySettleCalcAdvSettleFee advSettleFee = new EarlySettleCalcAdvSettleFee();
        advSettleFee.setEarlySettleAdvSettleFeeCalcType(earlySettleAdvSettleFeeCalcType);
        advSettleFee.setRepayDay(orderContext.getRepayDay());
        advSettleFee.setBafflePrincipleInterest(bafflePrincipleInterest);
        return advSettleFee;
    }
}

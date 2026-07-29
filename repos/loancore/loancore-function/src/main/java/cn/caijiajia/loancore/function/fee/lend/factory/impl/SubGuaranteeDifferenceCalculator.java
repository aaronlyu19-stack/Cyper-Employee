package cn.caijiajia.loancore.function.fee.lend.factory.impl;

import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;
import cn.caijiajia.loancore.function.fee.lend.factory.ISubGuaranteeFeeCalculator;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/12 4:35 PM
 */
public class SubGuaranteeDifferenceCalculator implements ISubGuaranteeFeeCalculator {
    @Override
    public List<TermSubGuaranteeFee> calculate(CalcTermSubGuaranteeFee guaranteeFee) {
        Map<Integer, TermPrincipalInterest> principalInterestMap = ClsCollectionUtil.toMap(guaranteeFee.getTermPrincipalInterests(),
                TermPrincipalInterest::getTermNo);
        Map<Integer, TermPrincipalInterest> subTerms = GuaranteeDifferenceCalculator.calcPrincipalInterestByRate(guaranteeFee.getCalcTermPrincipalInterest(),
                guaranteeFee.getSubGuaranteeCutLine());
        return calcSubGuaranteeFee(guaranteeFee.getTermGuaranteeFees(), principalInterestMap, subTerms);
    }

    /**
     * 计算子担保费
     *
     * @param termGuaranteeFeeBOS 担保费对象
     * @param termBaseBos         本息对象（以保费切线计）
     * @param subTerms            本息对象（以子保费切线计）
     * @return 子保费对象
     */
    private static List<TermSubGuaranteeFee> calcSubGuaranteeFee(List<TermGuaranteeFee> termGuaranteeFeeBOS,
                                                                 Map<Integer, TermPrincipalInterest> termBaseBos,
                                                                 Map<Integer, TermPrincipalInterest> subTerms) {
        return termGuaranteeFeeBOS.stream().map(
                        termGuaranteeFeeBO -> {
                            TermPrincipalInterest termBaseAmtBO = termBaseBos.get(termGuaranteeFeeBO.getTermNo());
                            return calcTermSubGuaranteeFee(termBaseAmtBO, subTerms.get(termBaseAmtBO.getTermNo()), termGuaranteeFeeBO.getGuaranteeFee());
                        }
        ).collect(Collectors.toList());
    }

    /**
     * 每期子保费计算
     *
     * @param termBaseAmtBo    本息对象（以保费切线计）
     * @param subTerm          本息对象（以子保费切线计）
     * @param termGuaranteeFee 总担保费
     * @return 子保费对象
     */
    private static TermSubGuaranteeFee calcTermSubGuaranteeFee(TermPrincipalInterest termBaseAmtBo, TermPrincipalInterest subTerm, BigDecimal termGuaranteeFee) {
        BigDecimal subTermGuaranteeFeeIn = subTerm.amount().subtract(termBaseAmtBo.amount());
        BigDecimal subTermGuaranteeFeeOut = termGuaranteeFee.subtract(subTermGuaranteeFeeIn);
        return TermSubGuaranteeFee.builder()
                .subGuaranteeFeeIn(subTermGuaranteeFeeIn).subGuaranteeFeeOut(subTermGuaranteeFeeOut).build();
    }
}

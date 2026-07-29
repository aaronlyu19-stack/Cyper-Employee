package cn.caijiajia.loancore.function.fee.lend.factory.impl;

import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterestBase;
import cn.caijiajia.loancore.function.fee.lend.PrincipalAndInterestFunction;
import cn.caijiajia.loancore.function.fee.lend.factory.IGuaranteeFeeCalculator;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc: 差额法计算保费
 *
 * @author 1+7
 * @date 2024/8/7 9:40 AM
 */
public class GuaranteeDifferenceCalculator implements IGuaranteeFeeCalculator {

    @Override
    public List<TermGuaranteeFee> calculate(CalcTermGuaranteeFee guaranteeFeeInputBo) {
        // 本息对象
        Map<Integer, TermPrincipalInterest> termBaseBos = ClsCollectionUtil.toMap(guaranteeFeeInputBo.getTermPrincipalInterests(),
                TermPrincipalInterest::getTermNo);
        Map<Integer, TermPrincipalInterest> allTerms = calcPrincipalInterestByRate(guaranteeFeeInputBo.getCalcTermPrincipalInterest(),
                guaranteeFeeInputBo.getAnnualRate());
        // 保费计算
        return calcTermGuaranteeFeeBOS(termBaseBos, allTerms);
    }

    public static Map<Integer, TermPrincipalInterest> calcPrincipalInterestByRate(CalcTermPrincipalInterestBase calcBase, BigDecimal annualFeeRate) {
        CalcTermPrincipalInterest target = new CalcTermPrincipalInterest();
        BeanUtils.copyProperties(calcBase, target);
        target.setAnnualRate(annualFeeRate);
        List<TermPrincipalInterest> termAllPrincipalInterests = PrincipalAndInterestFunction.calcTermPrincipalInterest(target);
        return ClsCollectionUtil.toMap(termAllPrincipalInterests, TermPrincipalInterest::getTermNo);
    }

    /**
     * 计算担保费
     *
     * @param termBaseBos        本息对象（以保费切线计）
     * @param totalTermBaseBOMap 本息对象（以借据费率计）
     * @return 保费对象
     */
    private static List<TermGuaranteeFee> calcTermGuaranteeFeeBOS(Map<Integer, TermPrincipalInterest> termBaseBos, Map<Integer, TermPrincipalInterest> totalTermBaseBOMap) {
        return termBaseBos.values().stream().map(termBaseAmtBO -> {
            // 保费
            BigDecimal termGuaranteeFee = totalTermBaseBOMap.get(termBaseAmtBO.getTermNo()).amount().subtract(termBaseAmtBO.amount());
            return TermGuaranteeFee.builder().termNo(termBaseAmtBO.getTermNo()).guaranteeFee(termGuaranteeFee).build();
        }).collect(Collectors.toList());
    }

}

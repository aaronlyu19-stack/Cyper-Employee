package cn.caijiajia.loancore.function.fee.lend.factory.impl;

import cn.caijiajia.loancore.function.bo.LoanRate;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcInterestBaseData;
import cn.caijiajia.loancore.function.fee.utils.TermCalculateUtil;

import java.util.List;
import java.util.Map;

/**
 * desc: 等额本息-按期
 *
 * @author 1+7
 * @date 2024/8/6 4:57 PM
 */
public class EqualPrincipalAndInterestCalculator extends BasePrincipalAndInterestCalculator {

    @Override
    protected List<TermPrincipalInterest> doCalculate(CalcInterestBaseData baseData,
                                                      LoanRate loanRate,
                                                      Map<Integer, Integer> integerCalcInterestTypeDataMap) {
        return TermCalculateUtil.equalPrincipalAndInterest(baseData, loanRate.getTermRate());
    }

}

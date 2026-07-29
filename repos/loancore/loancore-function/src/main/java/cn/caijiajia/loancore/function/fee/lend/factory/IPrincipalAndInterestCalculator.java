package cn.caijiajia.loancore.function.fee.lend.factory;

import cn.caijiajia.loancore.function.bo.CalcTermPrincipalInterestInner;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;

import java.util.List;

/**
 * desc: 还款计划计算（只包含本息）
 *
 * @author 1+7
 * @date 2024/8/6 4:56 PM
 */
public interface IPrincipalAndInterestCalculator {

    /**
     * 本息计算
     */
    List<TermPrincipalInterest> calculate(CalcTermPrincipalInterestInner calcTermPrincipalInterestInner);

}

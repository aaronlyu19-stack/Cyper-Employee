package cn.caijiajia.loancore.component.processor.adapter.lend;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.PrincipalAndInterestFunction;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 分期本息计算适配器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/11
 */
@Component
public class TermPrincipalAndInterestAdapter {

    /**
     * 计算本息
     *
     * @param lendContext
     * @return
     */
    public List<TermPrincipalInterest> calculateTermPrincipalAndInterest(LendContext lendContext) {
        final LoanBO loan = lendContext.getLoan();
        final LendConfig lendConfig = lendContext.getLendConfig();
        // 1. 本息回灌场景
        if (Indicator.isTrue(lendConfig.getPrincipalAndInterestRecharge())) {
            final List<TermRechargeBO> termRechargeList = ObjectUtil.getWithoutNull(loan.getTermRechargeList(), "回灌还款计划不能为空");
            return PrincipalAndInterestMapper.INSTANCE.rechargeTermPrincipalInterest(termRechargeList);
        }
        // 2. 本息计算场景
        final List<TermWihBigDecimalBO> termList = lendContext.getCurrentTermList();
        final CalcTermPrincipalInterest calcTermPrincipalInterest = PrincipalAndInterestMapper.INSTANCE.buildCalcTermPrincipalInterest(loan, lendConfig, termList,lendContext.isFirstCalcInterestByDay());
        if (Indicator.isTrue(lendConfig.getGuarantee())) {
            // 有保费场景下本息计算利率需要用保费切线
            calcTermPrincipalInterest.setAnnualRate(lendConfig.getGuaranteeFeeTangent());
        }
        return PrincipalAndInterestFunction.calcTermPrincipalInterest(calcTermPrincipalInterest);
    }


}

package cn.caijiajia.loancore.function.fee.lend.factory;

import cn.caijiajia.loancore.common.type.CalcInterestType;
import cn.caijiajia.loancore.common.type.GuaranteeFeeCalcMethod;
import cn.caijiajia.loancore.common.type.RepayMethod;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.factory.impl.*;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/7 3:00 PM
 */
public class FeeFactory {

    // 本息计算
    private static final Map<String, IPrincipalAndInterestCalculator> REPAY_METHOD_IMPL_MAP = Maps.newHashMap();
    // 担保费计算
    private static final Map<String, IGuaranteeFeeCalculator> GUARANTEE_FEE_LIST_FUNCTION = Maps.newHashMap();
    private static final Map<String, ISubGuaranteeFeeCalculator> SUB_GUARANTEE_FEE_LIST_FUNCTION = Maps.newHashMap();

    static {
        /*****************************************************本息计算***************************************************/
        // 等额本息
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.AI).calcInterestType(CalcInterestType.BY_TERM)
                .build()), new EqualPrincipalAndInterestCalculator());
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.AI).calcInterestType(CalcInterestType.BY_DAY)
                .build()), new EqualPrincipalAndInterestByDayCalculator());
        // 等额本息
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.AP).calcInterestType(CalcInterestType.BY_TERM)
                .build()), new EqualPrincipalCalculator());
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.AP).calcInterestType(CalcInterestType.BY_DAY)
                .build()), new EqualPrincipalByDayCalculator());
        // 一次性还本付息
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.OT).calcInterestType(CalcInterestType.BY_DAY)
                .build()), new OncePrincipalAndInterestCalculator());
        // 先息后本
        REPAY_METHOD_IMPL_MAP.put(getPrincipalAndInterestKey(CalcTermPrincipalInterest.builder()
                .repayMethod(RepayMethod.IF).calcInterestType(CalcInterestType.BY_TERM)
                .build()), new InterestBeforePrincipal());

        /*****************************************************担保费计算***************************************************/
        GUARANTEE_FEE_LIST_FUNCTION.put(GuaranteeFeeCalcMethod.DIFF.name(), new GuaranteeDifferenceCalculator());

        /*****************************************************子担保费计算***************************************************/
        SUB_GUARANTEE_FEE_LIST_FUNCTION.put(GuaranteeFeeCalcMethod.DIFF.name(), new SubGuaranteeDifferenceCalculator());
    }


    /**
     * 获取本息计算实现类
     *
     * @param calcBO 本息计算对象
     * @return 本息计算实现类
     */
    public static IPrincipalAndInterestCalculator getPrincipalAndInterestService(CalcTermPrincipalInterest calcBO) {
        String key = getPrincipalAndInterestKey(calcBO);
        return REPAY_METHOD_IMPL_MAP.get(key);
    }

    private static String getPrincipalAndInterestKey(CalcTermPrincipalInterest calcBO) {
        return calcBO.getRepayMethod().name() + "_" + calcBO.getCalcInterestType().name();
    }

    /**
     * 获取担保费计算实现类
     *
     * @param calcBO 担保费计算对象
     * @return 担保费计算实现类
     */
    public static IGuaranteeFeeCalculator getGuaranteeFeeCalculator(CalcTermGuaranteeFee calcBO) {
        String key = getGuaranteeKey(calcBO);
        return GUARANTEE_FEE_LIST_FUNCTION.get(key);
    }

    private static String getGuaranteeKey(CalcTermGuaranteeFee calcBO) {
        return calcBO.getGuaranteeFeeCalcMethod().name();
    }

    /**
     * 获取担保费计算实现类
     *
     * @param calcBO 担保费计算对象
     * @return 担保费计算实现类
     */
    public static ISubGuaranteeFeeCalculator getSubGuaranteeFeeCalculator(CalcTermSubGuaranteeFee calcBO) {
        String key = getSubGuaranteeKey(calcBO);
        return SUB_GUARANTEE_FEE_LIST_FUNCTION.get(key);
    }

    private static String getSubGuaranteeKey(CalcTermSubGuaranteeFee calcBO) {
        return calcBO.getSubGuaranteeFeeCalcMethod().name();
    }

}

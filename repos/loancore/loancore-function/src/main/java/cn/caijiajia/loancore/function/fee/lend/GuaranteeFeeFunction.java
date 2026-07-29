package cn.caijiajia.loancore.function.fee.lend;

import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;
import cn.caijiajia.loancore.function.fee.lend.factory.FeeFactory;
import cn.caijiajia.loancore.function.fee.lend.factory.IGuaranteeFeeCalculator;
import cn.caijiajia.loancore.function.fee.lend.factory.ISubGuaranteeFeeCalculator;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ValidateUtil;

import java.util.List;

/**
 * desc: 担保费计算类
 *
 * @author 1+7
 * @date 2024/7/30 3:14 PM
 */
public class GuaranteeFeeFunction {

    /**
     * 保费计算
     */
    public static List<TermGuaranteeFee> calcGuaranteeFee(CalcTermGuaranteeFee calcTermGuaranteeFee) {
        ValidateUtil.validate(calcTermGuaranteeFee);

        IGuaranteeFeeCalculator guaranteeFeeCalculator = FeeFactory.getGuaranteeFeeCalculator(calcTermGuaranteeFee);
        // 担保费收取方式目前只支持：`按差额` 收取
        ExceptionUtils.checkArgument(guaranteeFeeCalculator != null,
                String.format("不支持的担保费收取方式:%s", calcTermGuaranteeFee.getGuaranteeFeeCalcMethod()));
        return guaranteeFeeCalculator.calculate(calcTermGuaranteeFee);
    }

    /**
     * 子保费计算
     */
    public static List<TermSubGuaranteeFee> calcSubGuaranteeFee(CalcTermSubGuaranteeFee calcTermSubGuaranteeFee) {
        ValidateUtil.validate(calcTermSubGuaranteeFee);

        ISubGuaranteeFeeCalculator guaranteeFeeCalculator = FeeFactory.getSubGuaranteeFeeCalculator(calcTermSubGuaranteeFee);
        // 担保费收取方式目前只支持：`按差额` 收取
        ExceptionUtils.checkArgument(guaranteeFeeCalculator != null,
                String.format("不支持的担保费收取方式:%s", calcTermSubGuaranteeFee.getSubGuaranteeFeeCalcMethod()));
        return guaranteeFeeCalculator.calculate(calcTermSubGuaranteeFee);
    }


}

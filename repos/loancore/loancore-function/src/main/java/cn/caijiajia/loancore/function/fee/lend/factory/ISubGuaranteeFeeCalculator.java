package cn.caijiajia.loancore.function.fee.lend.factory;

import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;

import java.util.List;

/**
 * desc: 子保费计算类
 *
 * @author 1+7
 * @date 2024/8/7 9:37 AM
 */
public interface ISubGuaranteeFeeCalculator {

    List<TermSubGuaranteeFee> calculate(CalcTermSubGuaranteeFee guaranteeFee);
}

package cn.caijiajia.loancore.function.fee.lend.factory;

import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;

import java.util.List;

/**
 * desc: 保费计算类
 *
 * @author 1+7
 * @date 2024/8/7 9:37 AM
 */
public interface IGuaranteeFeeCalculator {

    List<TermGuaranteeFee> calculate(CalcTermGuaranteeFee guaranteeFee);
}

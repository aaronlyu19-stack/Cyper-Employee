package cn.caijiajia.loancore.component.processor.adapter.lend;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.mapper.GuaranteeMapper;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.input.CalcTermSubGuaranteeFee;
import cn.caijiajia.loancore.function.fee.lend.GuaranteeFeeFunction;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 分期保费计算适配器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/11
 */
@Component
public class TermGuaranteeAdapter {

    /**
     * 计算担保费
     */
    public List<TermGuaranteeFee> calculateTermGuarantee(LendContext lendContext) {
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(lendContext.getLendConfig());
        final List<TermWihBigDecimalBO> termList = ObjectUtil.getWithoutNull(lendContext.getCurrentTermList());
        final LoanBO loanBO = ObjectUtil.getWithoutNull(lendContext.getLoan());
        CalcTermGuaranteeFee calcTermGuaranteeFee = GuaranteeMapper.INSTANCE.buildCalcTermGuaranteeFee(loanBO, lendConfig, termList, lendContext.isFirstCalcInterestByDay());
        return GuaranteeFeeFunction.calcGuaranteeFee(calcTermGuaranteeFee);
    }

    /**
     * 计算子担保费
     */
    public List<TermSubGuaranteeFee> calculateTermSubGuarantee(LendContext lendContext, List<TermGuaranteeFee> guaranteeFees) {
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(lendContext.getLendConfig());
        final LoanBO loanBO = ObjectUtil.getWithoutNull(lendContext.getLoan());
        final List<TermWihBigDecimalBO> termList = ObjectUtil.getWithoutNull(lendContext.getCurrentTermList());
        CalcTermSubGuaranteeFee calcTermSubGuaranteeFee = GuaranteeMapper.INSTANCE.buildCalcTermSubGuaranteeFee(loanBO, lendConfig, termList, guaranteeFees, lendContext.isFirstCalcInterestByDay());
        return GuaranteeFeeFunction.calcSubGuaranteeFee(calcTermSubGuaranteeFee);
    }

}

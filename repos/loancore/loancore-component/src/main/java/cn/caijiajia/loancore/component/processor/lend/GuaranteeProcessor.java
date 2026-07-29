package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.mapper.GuaranteeMapper;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermGuaranteeAdapter;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermGuaranteeFee;
import cn.caijiajia.loancore.function.bo.TermSubGuaranteeFee;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * <pre>
 * 放款保费计算组件
 * 1. 计算担保费
 * 2. 计算子担保费
 * 3.更新当前分期计划
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class GuaranteeProcessor extends BaseLendProcessor<LendContext> {

    @Autowired
    private TermGuaranteeAdapter termGuaranteeAdapter;

    @Override
    protected ExecuteStatus doProcess(LendContext context) {
        // 1. 计算担保费
        final List<TermGuaranteeFee> guaranteeFees = calculateGuaranteeFee(context);
        // 2. 计算子担保费
        final List<TermSubGuaranteeFee> subGuaranteeFees = calculateSubGuaranteeFee(context, guaranteeFees);
        // 3.更新当前分期计划
        updateTerm(context, guaranteeFees, subGuaranteeFees);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 更新当前分期计划
     *
     * @param context
     * @param guaranteeFees
     * @param subGuaranteeFees
     */
    private void updateTerm(LendContext context, List<TermGuaranteeFee> guaranteeFees, List<TermSubGuaranteeFee> subGuaranteeFees) {
        final Map<Integer, TermGuaranteeFee> guaranteeFeeMap = ClsCollectionUtil.toMap(guaranteeFees, TermGuaranteeFee::getTermNo, Function.identity());
        final Map<Integer, TermSubGuaranteeFee> subGuaranteeFeeMap = ClsCollectionUtil.toMap(subGuaranteeFees, TermSubGuaranteeFee::getTermNo, Function.identity());
        ObjectUtil.getWithoutNull(context.getCurrentTermList()).forEach(term -> {
            GuaranteeMapper.INSTANCE.updateTermGuaranteeFee(guaranteeFeeMap.get(term.getTermNo()), term);
            GuaranteeMapper.INSTANCE.updateTermSubGuaranteeFee(subGuaranteeFeeMap.get(term.getTermNo()), term);
        });
    }

    /**
     * 计算担保费
     *
     * @param context
     * @return
     */
    private List<TermGuaranteeFee> calculateGuaranteeFee(LendContext context) {
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(context.getLendConfig());
        // 1.无保费
        if (Indicator.isFalse(lendConfig.getGuarantee())) {
            return Lists.newArrayList();
        }
        // 2.保费回灌
        if (Indicator.isTrue(lendConfig.getGuaranteeRecharge())) {
            final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
            final List<TermRechargeBO> termRechargeList = ObjectUtil.getWithoutNull(loanBO.getTermRechargeList());
            return GuaranteeMapper.INSTANCE.rechargeTermGuarantee(termRechargeList);
        }
        // 3. 计算担保费
        return termGuaranteeAdapter.calculateTermGuarantee(context);

    }

    /**
     * 计算子担保费
     *
     * @param context
     * @param guaranteeFees
     * @return
     */
    private List<TermSubGuaranteeFee> calculateSubGuaranteeFee(LendContext context, List<TermGuaranteeFee> guaranteeFees) {
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(context.getLendConfig());
        // 1.无子保费
        if (Indicator.isFalse(lendConfig.getDoubleGuarantee())) {
            return Lists.newArrayList();
        }
        return termGuaranteeAdapter.calculateTermSubGuarantee(context, guaranteeFees);
    }
}

package cn.caijiajia.loancore.component.processor.adapter.repay;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.adapter.sync.AdjustFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.bo.RechargeComponent;
import cn.caijiajia.loancore.function.fee.repay.RepayRechargeFunction;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Created by caijiajia on 2018/5/23.
 * RepayRechargeFunctionAdapter
 */
@Component
@Setter
public class RepayRechargeFunctionAdapter {
    @Autowired
    private LendUtilService lendUtilService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private AdjustFunctionAdapter adjustFunctionAdapter;

    /**
     * 还款回灌
     *
     * @param orderContext orderContext
     * @return List<TermBO>
     */
    public List<TermBO> rechargeSchdAmt(RepayOrderContext orderContext) {
        Map<Integer, RepayTermRechargeBO> chargeMap = orderContext.getRepayLoanBO()
                .getRepayTermRechargeList().stream().collect(Collectors.toMap(RepayTermRechargeBO::getTermNo,
                        Function.identity()));
        return orderContext.getCurrentTermBOList().stream().filter(it -> chargeMap.containsKey(it.getTermNo()))
                .map(termBO -> {
                    RepayTermRechargeBO repayTermRechargeBO = chargeMap.get(termBO.getTermNo());
                    return AdjustFunctionAdapter.buildRepayRecharge(termBO, repayTermRechargeBO);
                }).collect(Collectors.toList());
    }

    /**
     * 构建回灌后的计划
     *
     * @param termBO       termBO
     * @param rechargeBO   rechargeBO
     * @return TermBO
     */
    public TermBO buildRepayRecharge(TermBO termBO,
                                     RepayTermRechargeBO rechargeBO) {
        for (TermComponentType componentType : TermComponentType.getTermSumComponent()) {
            //原始
            Integer schdAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.SCHD);
            Integer unpaidAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.UNPAID);
            Integer adjustAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.ADJUST);
            //回灌的后值
            Integer afterSchdAmt = LoanAmtReflectionUtil.getTermAmt(rechargeBO, componentType, ComponentAmountType.SCHD);
            //更新分期计划
            RechargeComponent component = RepayRechargeFunction.rechargeSchdAmount(schdAmt,
                    unpaidAmt, adjustAmt, afterSchdAmt);
            updateComponent(termBO, component, componentType);
        }
        return termBO;
    }

    /**
     * 更新计划
     *
     * @param termBo       termBO
     * @param component    component
     * @param componentType componentType
     */
    private void updateComponent(TermBO termBo, RechargeComponent component, TermComponentType componentType) {
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.SCHD, component.getSchdAmount());
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.UNPAID, component.getUnpaidAmount());
        LoanAmtReflectionUtil.updateTerm(termBo, componentType, ComponentAmountType.ADJUST, component.getAdjustAmount());
    }

}

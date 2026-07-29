package cn.caijiajia.loancore.component.processor.adapter.sync;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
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

@Component
@Setter
public class AdjustFunctionAdapter {
    @Autowired
    private LendUtilService lendUtilService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    /**
     * 分期回灌
     *
     * @return
     */
    public List<TermBO> rechargeSchdAmt(SyncTermBO syncTermBO,
                                        List<TermBO> currentTermBOList) {
        Map<Integer, SyncTermItemBO> chargeMap = syncTermBO
                .getSyncTermItemBOS().stream().collect(Collectors.toMap(SyncTermItemBO::getTermNo,
                        Function.identity()));
        return currentTermBOList.stream()
                .map(termBO -> {
                    if(!chargeMap.containsKey(termBO.getTermNo())){
                        return termBO;
                    }
                    SyncTermItemBO itemBO = chargeMap.get(termBO.getTermNo());
                    return buildRepayRecharge(termBO, itemBO);
                }).collect(Collectors.toList());
    }

    public static TermBO buildRepayRecharge(TermBO termBO,
                                            SyncTermItemBO itemBO) {
        for (TermComponentType componentType : TermComponentType.getTermSumComponent()) {
            //原始
            Integer schdAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.SCHD);
            Integer unpaidAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.UNPAID);
            Integer adjustAmt = LoanAmtReflectionUtil.getTermAmt(termBO, componentType, ComponentAmountType.ADJUST);
            //回灌的后值
            Integer afterSchdAmt = LoanAmtReflectionUtil.getTermAmt(itemBO, componentType, ComponentAmountType.SCHD);
            if(afterSchdAmt == null){
                continue;
            }
            //更新分期计划
            RechargeComponent component = RepayRechargeFunction.rechargeSchdAmount(schdAmt,
                    unpaidAmt, adjustAmt, afterSchdAmt);
            LoanAmtReflectionUtil.updateComponent(termBO, component, componentType);
        }
        return termBO;
    }


}

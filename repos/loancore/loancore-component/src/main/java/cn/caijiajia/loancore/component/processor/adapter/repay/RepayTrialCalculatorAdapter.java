package cn.caijiajia.loancore.component.processor.adapter.repay;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayCalculatorFactory;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RepayTrialCalculatorAdapter {
    @Autowired
    private RepayCalculatorFactory repayCalculatorFactory;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    public Map<String, List<TermBO>> processTrial(RepayContext context) {
        // 变更结果
        Map<String, List<TermBO>> postTermBOMap = Maps.newHashMap();
        Map<RepaySceneEnum, List<RepayLoanBO>> repaySceneEnumListMap
                = RepayUtilService.orderRepayLoan(context.getRepayBO().getRepayLoanList());
        int leftRepayAmount = context.getRepayBO().getRepayAmount();
        for (RepaySceneEnum sceneEnum : RepaySceneEnum.repaySceneSortList) {
            if (!repaySceneEnumListMap.containsKey(sceneEnum)) {
                continue;
            }
            List<RepayLoanBO> repayLoanBOS = repaySceneEnumListMap.get(sceneEnum);
            for (RepayLoanBO loanItem : repayLoanBOS) {
                // 计算各场景下订单应还
                List<TermBO> postTermBOS = postTermBOMap.get(loanItem.getBillNo());
                if (CollectionUtils.isEmpty(postTermBOS)) {
                    // copy新对象作为本次计算入参
                    postTermBOS = repayMapperProxy.copyFromTermBO(context.getTermMap().get(loanItem.getBillNo()));
                }
                // 计算还款计划
                postTermBOS = this.calc(postTermBOS, context, loanItem);
//                postTermBOMap.putIfAbsent(loanItem.getBillNo(), postTermBOS);
                if (context.getRepayBO().getTrial() == Indicator.Y) {
                    Optional<Integer> totalUnpaid = handleTrial(loanItem, postTermBOS, leftRepayAmount);
                    //模式变更需要全部重算
                    if (!totalUnpaid.isPresent()) {
                        return processTrial(context);
                    }
                    leftRepayAmount = leftRepayAmount - totalUnpaid.get();
                }
                // 覆盖中间态应还
                postTermBOMap.put(loanItem.getBillNo(), postTermBOS);
            }
        }
        return postTermBOMap;
    }

    private List<TermBO> calc(List<TermBO> postTermBOS, RepayContext context, RepayLoanBO loanItem) {
        RepayOrderContext repayOrderContext = repayMapperProxy.buildRepayOrderContext(context, loanItem, postTermBOS);
        //调整应还
        IRepayCalculatorService repayCalculatorService = repayCalculatorFactory.getRepayCalculatorService(RepayUtilService.repayTrialType(repayOrderContext));
        repayCalculatorService.calculator(repayOrderContext);
        return repayOrderContext.getCurrentTermBOList();
    }

    private Optional<Integer> handleTrial(RepayLoanBO repayLoanBO,
                                             List<TermBO> currentTermBOList,
                                             int leftRepayAmount) {
        Set<Integer> repayTermNos = repayLoanBO.getRepayTermList().stream().map(RepayTermBO::getTermNo).collect(Collectors.toSet());
        //校验金额
        List<TermBO> decimalBOS = currentTermBOList.stream().filter(it -> repayTermNos.contains(it.getTermNo())).collect(Collectors.toList());
        int totalUnpaid = decimalBOS.stream().mapToInt(LoanAmtReflectionUtil::totalUnpaidAmt).sum();
        //需要重算的场景，修改模式为到期还款，不再使用调整后的金额
        if (totalUnpaid > leftRepayAmount && RepaySceneEnum.recalcRepaySceneList.contains(repayLoanBO.getRepayTermList().get(0).getRepaySceneEnum())) {
            repayLoanBO.getRepayTermList().forEach(it -> it.setRepaySceneEnum(RepaySceneEnum.DUE_REPAY));
            return Optional.empty();
        }
        return Optional.of(totalUnpaid);
    }

}

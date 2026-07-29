package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayTrialCalculatorAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 按还款模式调整还款计划
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class RepayTrialProcessor extends BaseRepayProcessor<RepayContext> {
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private RepayTrialCalculatorAdapter repayTrialCalculatorAdapter;
    @Autowired
    private RepayUtilService repayUtilService;

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        Map<String, List<TermBO>> trialMap = repayTrialCalculatorAdapter.processTrial(context);
        // 更新currentTermMap应还
        updateContext(trialMap, context);
        // 应还变更结果
        List<LoanChangeBO> repaySchdAdjustResultMap = repayUtilService.transferChangeBOMap(context.getLoanMap(), context.getTermMap(),
                context.getCurrentTermMap(), context.getRepayBO(),context.getTermTagMap());
        List<LoanChangeBO> adjustResult = CollectionUtils.isEmpty(context.getRepayAdjustResult()) ? Lists.newArrayList() : context.getRepayAdjustResult();
        adjustResult.addAll(repaySchdAdjustResultMap);
        context.setRepayAdjustResult(adjustResult);
        return ExecuteStatus.CONTINUE;
    }

    private void updateContext(Map<String, List<TermBO>> innerTermBOMap, RepayContext context) {
        Map<String, List<TermBO>> currentTermMap = context.getCurrentTermMap();
        for (Map.Entry<String, List<TermBO>> entry : currentTermMap.entrySet()) {
            final String billNo = entry.getKey();
            List<TermBO> calcTerms = innerTermBOMap.get(billNo);
            Map<Integer, TermBO> map = currentTermMap.get(billNo).stream()
                    .collect(Collectors.toMap(TermBO::getTermNo, Function.identity()));
            for (TermBO cacTerm : calcTerms) {
                repayMapperProxy.updateTermBO(cacTerm, map.get(cacTerm.getTermNo()));
            }
        }
    }

}

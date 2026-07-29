package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.SubRepayBO;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/21 5:46 PM
 */
@Component
public class JointSubLoanConfigProcessor extends BaseRepayProcessor<RepayContext> {
    @Override
    protected ExecuteStatus doProcess(RepayContext contextV2) {
        // 获取子订单配置
        SubRepayBO subRepayBO = contextV2.getSubRepayBO();
        Map<String, LendConfig> lendConfigMap = buildSubLoanConfig(contextV2.getLendConfigMap(), subRepayBO.getSubLoanMap());
        Map<String, RepayConfig> repayConfigMap = buildRepayConfig(contextV2.getRepayConfigMap(), subRepayBO.getSubLoanMap());
        subRepayBO.setSubLendConfigMap(lendConfigMap).setSubRepayConfigMap(repayConfigMap);
        return ExecuteStatus.CONTINUE;
    }

    private static Map<String, LendConfig> buildSubLoanConfig(Map<String, LendConfig> mainLendConfigMap, Map<String, LoanBO> subLoanMap) {
        return subLoanMap.entrySet().stream()
                .collect(Collectors.toMap(e-> e.getValue().getBillNo(), e -> {
                    LendConfig lendConfig = mainLendConfigMap.get(e.getValue().getMainBillNo());
                    lendConfig.setGuaranteeFeeTangent(e.getValue().getFundCostIntRate());
                    return lendConfig;
                }));
    }


    private static Map<String, RepayConfig> buildRepayConfig(Map<String, RepayConfig> repayConfigMap, Map<String, LoanBO> subLoanMap) {
        return subLoanMap.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getValue().getBillNo(), entry -> repayConfigMap.get(entry.getValue().getMainBillNo())));
    }
}
